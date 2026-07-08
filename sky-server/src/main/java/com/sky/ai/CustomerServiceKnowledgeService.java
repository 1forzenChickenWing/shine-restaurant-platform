package com.sky.ai;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.constant.StatusConstant;
import com.sky.entity.AiKnowledgeDocument;
import com.sky.mapper.AiKnowledgeDocumentMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.time.LocalDateTime;

/**
 * AI 知识库检索服务。
 *
 * MySQL 的 ai_knowledge_document 表是知识库原文的持久化来源；
 * Redis Stack 只是向量索引层，负责相似度检索和加速。
 * 如果 Redis Stack 数据丢了，可以从 MySQL 全量重建索引。
 *
 * 为什么放在 {@code com.sky.ai} 包下，而不是 {@code service} 包：
 * 业务 service 包主要放菜品、订单、用户、购物车这些业务服务；
 * 这个类服务的是 AI 检索增强流程，属于 AI 基础能力，不直接承载某个业务表的 CRUD。
 *
 * 并发处理：
 * 多个用户同时第一次访问 AI 时，可能同时触发向量索引预热。这里用 {@link AtomicBoolean}
 * 加同步块保证启动后的预热只做一次，避免高并发下重复把整库文档写入 Redis Vector Store。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceKnowledgeService {

    private static final int DEFAULT_QUERY_MAX_CHARS = 40;
    private static final int MAX_QUERY_SEGMENTS = 5;
    private static final int TOP_K_PER_QUERY = 2;
    private static final int MAX_REFERENCE_DOCUMENTS = 4;
    private static final int EMBEDDING_BATCH_LIMIT = 10;
    private static final double SIMILARITY_THRESHOLD = 0.45d;

    private final ObjectProvider<VectorStore> vectorStoreProvider;
    private final AiKnowledgeDocumentMapper aiKnowledgeDocumentMapper;
    private final AtomicBoolean knowledgeIndexed = new AtomicBoolean(false);
    private final Object knowledgeIndexMonitor = new Object();

    /**
     * 根据用户原始问题检索客服参考话术，并拼成要塞给模型的提示片段。
     *
     * <p>这个方法是传统 RAG：用户问题 -> 向量检索 -> 取相关文档 -> 拼入 prompt。
     * 它不是 Agentic RAG，不会自己规划多轮检索，也不会让模型决定检索步骤。</p>
     */
    public String buildReferencePrompt(String userMessage) {
        VectorStore vectorStore = getVectorStore();
        if (vectorStore == null || !StringUtils.hasText(userMessage)) {
            return "";
        }

        ensureKnowledgeIndexed(vectorStore);

        List<String> queries = buildSearchQueries(userMessage, DEFAULT_QUERY_MAX_CHARS);
        Map<String, Document> documents = new LinkedHashMap<>();
        for (String query : queries) {
            SearchRequest searchRequest = SearchRequest.builder()
                    .query(query)
                    .topK(TOP_K_PER_QUERY)
                    .similarityThreshold(SIMILARITY_THRESHOLD)
                    .build();
            for (Document document : vectorStore.similaritySearch(searchRequest)) {
                documents.putIfAbsent(document.getId(), document);
                if (documents.size() >= MAX_REFERENCE_DOCUMENTS) {
                    break;
                }
            }
            if (documents.size() >= MAX_REFERENCE_DOCUMENTS) {
                break;
            }
        }

        if (documents.isEmpty()) {
            return "";
        }

        StringBuilder builder = new StringBuilder();
        builder.append("以下是客服话术知识库中检索到的参考内容。")
                .append("这些内容只用于辅助回复，不要机械照抄；")
                .append("涉及菜品、套餐、订单、价格、状态时，以工具查询到的实时业务数据为准。\n");

        int index = 1;
        for (Document document : documents.values()) {
            builder.append("\n[参考话术").append(index++).append("]\n")
                    .append(document.getText()).append('\n');
        }
        return builder.toString();
    }

    /**
     * 把 AI 用户消息增强成“客服话术参考 + 用户原问题”的格式。
     *
     * <p>为什么不把参考话术直接放 system prompt：
     * system prompt 是长期规则，适合放角色、边界、禁忌；
     * RAG 检索结果每个问题都不同，更适合跟当前 user message 一起传给模型。</p>
     */
    public String buildAugmentedUserMessage(String userMessage) {
        String referencePrompt = buildReferencePrompt(userMessage);
        if (!StringUtils.hasText(referencePrompt)) {
            return userMessage;
        }
        return referencePrompt + "\n\n用户当前问题：\n" + userMessage;
    }

    /**
     * 将单篇知识文档同步到向量库。
     *
     * MySQL 先保存原文，再调用这个方法写 Redis Stack。
     * 所以 Redis 写入失败不会导致知识文档丢失，只会让 vector_status 标记为失败。
     */
    public void indexKnowledgeDocument(AiKnowledgeDocument knowledgeDocument) {
        if (knowledgeDocument == null || knowledgeDocument.getId() == null) {
            return;
        }

        if (!StatusConstant.ENABLE.equals(knowledgeDocument.getStatus())) {
            deleteKnowledgeDocument(knowledgeDocument.getId());
            return;
        }

        VectorStore vectorStore = getVectorStore();
        if (vectorStore == null) {
            markVectorStatus(knowledgeDocument.getId(), 2, "Redis VectorStore 未启用或不可用");
            return;
        }

        try {
            vectorStore.delete(List.of(vectorDocumentId(knowledgeDocument.getId())));
            vectorStore.add(buildVectorDocuments(List.of(knowledgeDocument)));
            markVectorStatus(knowledgeDocument.getId(), 1, "同步成功");
            knowledgeIndexed.set(true);
        } catch (RuntimeException ex) {
            markVectorStatus(knowledgeDocument.getId(), 2, ex.getClass().getSimpleName() + ": " + ex.getMessage());
            log.warn("知识文档同步向量库失败 documentId={}, error={}: {}",
                    knowledgeDocument.getId(), ex.getClass().getSimpleName(), ex.getMessage());
        }
    }

    /**
     * 从 MySQL 全量重建 Redis Stack 向量索引。
     *
     * 这是 Redis Stack 作为索引层时必须有的“兜底按钮”：
     * Redis 数据丢了、索引坏了、批量导入文档后，都可以调用这个方法重建。
     */
    public void rebuildKnowledgeBase(String reason) {
        VectorStore vectorStore = getVectorStore();
        if (vectorStore == null) {
            log.info("Redis VectorStore 未启用，跳过知识库重建，原因: {}", reason);
            return;
        }

        List<AiKnowledgeDocument> allDocuments = aiKnowledgeDocumentMapper.selectList(null);
        List<String> allVectorIds = allDocuments.stream()
                .map(AiKnowledgeDocument::getId)
                .filter(id -> id != null)
                .map(CustomerServiceKnowledgeService::vectorDocumentId)
                .toList();
        if (!allVectorIds.isEmpty()) {
            vectorStore.delete(allVectorIds);
        }

        List<AiKnowledgeDocument> enabledDocuments = allDocuments.stream()
                .filter(document -> StatusConstant.ENABLE.equals(document.getStatus()))
                .toList();
        if (!enabledDocuments.isEmpty()) {
            for (List<Document> batch : splitVectorDocumentsByEmbeddingBatchLimit(buildVectorDocuments(enabledDocuments))) {
                vectorStore.add(batch);
            }
            enabledDocuments.forEach(document -> markVectorStatus(document.getId(), 1, "重建成功"));
        }
        knowledgeIndexed.set(true);
        log.info("AI 知识库向量索引重建完成，启用文档数量: {}, 原因: {}", enabledDocuments.size(), reason);
    }

    public void deleteKnowledgeDocument(Long id) {
        VectorStore vectorStore = getVectorStore();
        if (vectorStore == null || id == null) {
            return;
        }
        try {
            vectorStore.delete(List.of(vectorDocumentId(id)));
        } catch (RuntimeException ex) {
            log.warn("删除向量文档失败 documentId={}, error={}: {}", id, ex.getClass().getSimpleName(), ex.getMessage());
        }
    }

    private void ensureKnowledgeIndexed(VectorStore vectorStore) {
        if (knowledgeIndexed.get()) {
            return;
        }
        synchronized (knowledgeIndexMonitor) {
            if (knowledgeIndexed.get()) {
                return;
            }
            List<AiKnowledgeDocument> enabledDocuments = aiKnowledgeDocumentMapper.selectList(
                    new LambdaQueryWrapper<AiKnowledgeDocument>()
                            .eq(AiKnowledgeDocument::getStatus, StatusConstant.ENABLE));
            if (!enabledDocuments.isEmpty()) {
                for (List<Document> batch : splitVectorDocumentsByEmbeddingBatchLimit(buildVectorDocuments(enabledDocuments))) {
                    vectorStore.add(batch);
                }
                enabledDocuments.forEach(document -> markVectorStatus(document.getId(), 1, "预热成功"));
            }
            knowledgeIndexed.set(true);
            log.info("AI 知识库向量索引预热完成，启用文档数量: {}", enabledDocuments.size());
        }
    }

    private VectorStore getVectorStore() {
        try {
            return vectorStoreProvider.getIfAvailable();
        } catch (RuntimeException ex) {
            log.warn("Redis VectorStore 不可用，本轮 AI 回复不使用客服话术 RAG。error={}: {}",
                    ex.getClass().getSimpleName(), ex.getMessage());
            return null;
        }
    }

    /**
     * 把 MySQL 中持久化的知识文档转换成 Spring AI VectorStore 需要的 Document。
     *
     * 向量来自整段 text，所以 text 里同时放标题、分类、常见问法和正文：
     * 常见问法负责让相似问题更容易被召回，正文负责给模型提供回答依据。
     */
    public static List<Document> buildVectorDocuments(List<AiKnowledgeDocument> knowledgeDocuments) {
        List<Document> documents = new ArrayList<>();
        for (AiKnowledgeDocument knowledgeDocument : knowledgeDocuments) {
            if (knowledgeDocument == null || knowledgeDocument.getId() == null) {
                continue;
            }
            documents.add(new Document(
                    vectorDocumentId(knowledgeDocument.getId()),
                    toDocumentText(knowledgeDocument),
                    toMetadata(knowledgeDocument)
            ));
        }
        return documents;
    }

    /**
     * 生成向量检索 query。
     *
     * <p>用户问题很长时，整段直接检索可能被无关信息稀释，所以这里先按中文/英文标点切分。
     * 如果某个分片仍然过长，再按固定长度切开。这样不需要额外调用大模型总结，响应更稳定、成本也更低。</p>
     */
    public static List<String> buildSearchQueries(String question, int maxCharsPerQuery) {
        if (!StringUtils.hasText(question)) {
            return List.of();
        }
        int safeMaxChars = Math.max(8, maxCharsPerQuery);
        String normalizedQuestion = question.trim().replaceAll("\\s+", " ");
        if (normalizedQuestion.length() <= safeMaxChars) {
            return List.of(normalizedQuestion);
        }

        Set<String> allSegments = new LinkedHashSet<>();
        for (String sentence : normalizedQuestion.split("[，,。！？!?；;、]+")) {
            String trimmed = sentence.trim();
            if (!StringUtils.hasText(trimmed)) {
                continue;
            }
            addByFixedLength(allSegments, trimmed, safeMaxChars);
        }

        if (allSegments.isEmpty()) {
            addByFixedLength(allSegments, normalizedQuestion, safeMaxChars);
        }

        // 长问题的前半段经常是寒暄或背景，最后几句通常更接近用户真实诉求。
        // 所以当分片过多时保留最后 MAX_QUERY_SEGMENTS 个，避免把“帮我推荐一下”这类核心意图截掉。
        List<String> segments = List.copyOf(allSegments);
        if (segments.size() <= MAX_QUERY_SEGMENTS) {
            return segments;
        }
        return segments.subList(segments.size() - MAX_QUERY_SEGMENTS, segments.size());
    }

    /**
     * DashScope text-embedding-v4 limits one embedding request to at most 10 texts.
     * RedisVectorStore sends one embedding request for each add(...) call, so bulk indexing
     * must be split before writing to Redis Stack.
     */
    static List<List<Document>> splitVectorDocumentsByEmbeddingBatchLimit(List<Document> documents) {
        if (documents == null || documents.isEmpty()) {
            return List.of();
        }

        List<List<Document>> batches = new ArrayList<>();
        for (int start = 0; start < documents.size(); start += EMBEDDING_BATCH_LIMIT) {
            int end = Math.min(start + EMBEDDING_BATCH_LIMIT, documents.size());
            batches.add(documents.subList(start, end));
        }
        return batches;
    }

    private static void addByFixedLength(Set<String> result, String text, int maxChars) {
        if (text.length() <= maxChars) {
            result.add(text);
            return;
        }
        for (int start = 0; start < text.length(); start += maxChars) {
            result.add(text.substring(start, Math.min(start + maxChars, text.length())));
        }
    }

    private static String vectorDocumentId(Long id) {
        return "ai-knowledge-document-" + id;
    }

    private static String toDocumentText(AiKnowledgeDocument document) {
        return "知识标题：" + safeText(document.getTitle()) + "\n" +
                "知识分类：" + safeText(document.getCategory()) + "\n" +
                "用户常见问法：" + safeText(document.getQuestion()) + "\n" +
                "知识内容：" + safeText(document.getContent());
    }

    private static Map<String, Object> toMetadata(AiKnowledgeDocument document) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("type", "ai_knowledge_document");
        metadata.put("documentId", document.getId());
        metadata.put("category", safeText(document.getCategory()));
        metadata.put("sourceType", safeText(document.getSourceType()));
        return metadata;
    }

    private static String safeText(String text) {
        return StringUtils.hasText(text) ? text.trim() : "";
    }

    private void markVectorStatus(Long id, Integer vectorStatus, String remark) {
        AiKnowledgeDocument document = new AiKnowledgeDocument();
        document.setId(id);
        document.setVectorStatus(vectorStatus);
        document.setRemark(remark);
        document.setUpdateTime(LocalDateTime.now());
        aiKnowledgeDocumentMapper.updateById(document);
    }
}

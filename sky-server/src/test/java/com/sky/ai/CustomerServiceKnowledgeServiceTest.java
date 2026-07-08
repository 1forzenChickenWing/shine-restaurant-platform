package com.sky.ai;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;

import com.sky.entity.AiKnowledgeDocument;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomerServiceKnowledgeServiceTest {

    @Test
    void splitLongQuestionByChinesePunctuationForVectorSearch() {
        String question = "你好，我今天不知道吃什么，想要两个人吃，预算五十元以内，而且不要太辣，可以帮我推荐一下吗？";

        List<String> queries = CustomerServiceKnowledgeService.buildSearchQueries(question, 18);

        assertTrue(queries.size() > 1);
        assertTrue(queries.contains("预算五十元以内"));
        assertTrue(queries.get(queries.size() - 1).contains("推荐"));
    }

    @Test
    void keepTailSegmentsWhenQuestionHasNoPunctuation() {
        String question = "你好我今天一直在纠结到底吃什么前面这些都是背景信息可以忽略我真正想问的是两个人五十元以内不要太辣帮我推荐";

        List<String> queries = CustomerServiceKnowledgeService.buildSearchQueries(question, 15);

        assertTrue(queries.size() <= 5);
        assertTrue(queries.get(queries.size() - 1).contains("推荐"));
    }

    @Test
    void buildVectorDocumentsFromPersistedKnowledgeDocument() {
        AiKnowledgeDocument knowledge = AiKnowledgeDocument.builder()
                .id(12L)
                .title("退款取消话术")
                .category("售后")
                .question("能退款吗；下错单了怎么办")
                .content("先安抚用户，再提示以订单页可操作状态为准。")
                .build();

        List<Document> documents = CustomerServiceKnowledgeService.buildVectorDocuments(List.of(knowledge));

        assertEquals(1, documents.size());
        Document first = documents.get(0);
        assertEquals("ai-knowledge-document-12", first.getId());
        assertTrue(first.getText().contains("知识标题：退款取消话术"));
        assertTrue(first.getText().contains("用户常见问法"));
        assertTrue(first.getText().contains("知识内容"));
        assertEquals("ai_knowledge_document", first.getMetadata().get("type"));
        assertEquals(12L, first.getMetadata().get("documentId"));
    }

    @Test
    void splitVectorDocumentsByEmbeddingBatchLimit() {
        List<Document> documents = java.util.stream.LongStream.rangeClosed(1, 12)
                .mapToObj(id -> new Document("doc-" + id, "content-" + id, Map.of()))
                .toList();

        List<List<Document>> batches = CustomerServiceKnowledgeService.splitVectorDocumentsByEmbeddingBatchLimit(documents);

        assertEquals(2, batches.size());
        assertEquals(10, batches.get(0).size());
        assertEquals(2, batches.get(1).size());
        assertEquals("doc-1", batches.get(0).get(0).getId());
        assertEquals("doc-11", batches.get(1).get(0).getId());
    }
}

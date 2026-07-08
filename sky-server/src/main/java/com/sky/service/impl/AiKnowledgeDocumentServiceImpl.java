package com.sky.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.ai.CustomerServiceKnowledgeService;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.AiKnowledgeDocumentDTO;
import com.sky.entity.AiKnowledgeDocument;
import com.sky.mapper.AiKnowledgeDocumentMapper;
import com.sky.service.AiKnowledgeDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AiKnowledgeDocumentServiceImpl
        extends ServiceImpl<AiKnowledgeDocumentMapper, AiKnowledgeDocument>
        implements AiKnowledgeDocumentService {

    private final CustomerServiceKnowledgeService customerServiceKnowledgeService;

    @Override
    public Long createDocument(AiKnowledgeDocumentDTO dto) {
        validate(dto);
        AiKnowledgeDocument document = new AiKnowledgeDocument();
        BeanUtils.copyProperties(dto, document);
        document.setSourceType(StringUtils.hasText(dto.getSourceType()) ? dto.getSourceType() : "manual");
        document.setStatus(dto.getStatus() == null ? StatusConstant.ENABLE : dto.getStatus());
        document.setVectorStatus(0);
        fillCreateFields(document);
        save(document);

        if (StatusConstant.ENABLE.equals(document.getStatus())) {
            customerServiceKnowledgeService.indexKnowledgeDocument(document);
        }
        return document.getId();
    }

    @Override
    public void updateDocument(Long id, AiKnowledgeDocumentDTO dto) {
        validate(dto);
        AiKnowledgeDocument document = getById(id);
        if (document == null) {
            throw new IllegalArgumentException("知识文档不存在");
        }

        applyUpdate(dto, document);
        document.setId(id);
        document.setVectorStatus(0);
        fillUpdateFields(document);
        updateById(document);

        if (StatusConstant.ENABLE.equals(document.getStatus())) {
            customerServiceKnowledgeService.indexKnowledgeDocument(document);
        } else {
            customerServiceKnowledgeService.deleteKnowledgeDocument(id);
        }
    }

    @Override
    public void deleteDocument(Long id) {
        removeById(id);
        customerServiceKnowledgeService.deleteKnowledgeDocument(id);
    }

    @Override
    public void indexDocument(Long id) {
        AiKnowledgeDocument document = getById(id);
        if (document == null) {
            throw new IllegalArgumentException("知识文档不存在");
        }
        customerServiceKnowledgeService.indexKnowledgeDocument(document);
    }

    @Override
    public void rebuildVectorIndex() {
        customerServiceKnowledgeService.rebuildKnowledgeBase("admin");
    }

    @Override
    public List<AiKnowledgeDocument> listDocuments(Integer status, String category) {
        LambdaQueryWrapper<AiKnowledgeDocument> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(AiKnowledgeDocument::getStatus, status);
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(AiKnowledgeDocument::getCategory, category);
        }
        wrapper.orderByDesc(AiKnowledgeDocument::getUpdateTime);
        return list(wrapper);
    }

    private void fillCreateFields(AiKnowledgeDocument document) {
        LocalDateTime now = LocalDateTime.now();
        Long userId = BaseContext.getCurrentId();
        document.setCreateTime(now);
        document.setUpdateTime(now);
        document.setCreateUser(userId);
        document.setUpdateUser(userId);
    }

    private void fillUpdateFields(AiKnowledgeDocument document) {
        document.setUpdateTime(LocalDateTime.now());
        document.setUpdateUser(BaseContext.getCurrentId());
    }

    private void validate(AiKnowledgeDocumentDTO dto) {
        if (dto == null || !StringUtils.hasText(dto.getTitle()) || !StringUtils.hasText(dto.getContent())) {
            throw new IllegalArgumentException("知识文档标题和内容不能为空");
        }
    }

    private void applyUpdate(AiKnowledgeDocumentDTO dto, AiKnowledgeDocument document) {
        document.setTitle(dto.getTitle());
        document.setCategory(dto.getCategory());
        document.setQuestion(dto.getQuestion());
        document.setContent(dto.getContent());
        if (StringUtils.hasText(dto.getSourceType())) {
            document.setSourceType(dto.getSourceType());
        }
        if (dto.getStatus() != null) {
            document.setStatus(dto.getStatus());
        }
        document.setRemark(dto.getRemark());
    }
}

package com.sky.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.dto.AiKnowledgeDocumentDTO;
import com.sky.entity.AiKnowledgeDocument;

import java.util.List;

public interface AiKnowledgeDocumentService extends IService<AiKnowledgeDocument> {

    Long createDocument(AiKnowledgeDocumentDTO dto);

    void updateDocument(Long id, AiKnowledgeDocumentDTO dto);

    void deleteDocument(Long id);

    void indexDocument(Long id);

    void rebuildVectorIndex();

    List<AiKnowledgeDocument> listDocuments(Integer status, String category);
}

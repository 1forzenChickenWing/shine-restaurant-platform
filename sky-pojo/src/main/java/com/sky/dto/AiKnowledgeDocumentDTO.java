package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 后台维护 AI 知识库文档的请求体。
 */
@Data
public class AiKnowledgeDocumentDTO implements Serializable {

    private Long id;

    private String title;

    private String category;

    private String question;

    private String content;

    private String sourceType;

    private Integer status;

    private String remark;
}

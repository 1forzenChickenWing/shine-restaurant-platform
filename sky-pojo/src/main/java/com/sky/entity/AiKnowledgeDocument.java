package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * AI 知识库文档。
 *
 * 这张表是知识库的“事实来源”。Redis Stack 只保存向量索引，挂了可以从这张表重建。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiKnowledgeDocument implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    // 文档标题，例如“退款取消说明”“配送时效说明”。
    private String title;

    // 文档分类，例如“售后”“配送”“点餐推荐”。
    private String category;

    // 用户常见问法，用来提升向量检索命中率。
    private String question;

    // 知识正文，模型最终参考的主要内容。
    private String content;

    // 来源：manual 手动录入，file 文件导入，seed 初始化数据。
    private String sourceType;

    // 0 禁用，1 启用。只有启用文档会进入 RAG 检索。
    private Integer status;

    // 0 未同步，1 已同步，2 同步失败。
    private Integer vectorStatus;

    // 索引同步失败原因或备注。
    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Long createUser;

    private Long updateUser;
}

package com.sky.controller.admin;

import com.sky.dto.AiKnowledgeDocumentDTO;
import com.sky.entity.AiKnowledgeDocument;
import com.sky.result.Result;
import com.sky.service.AiKnowledgeDocumentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/ai/knowledge")
@Api(tags = "AI知识库管理")
public class AiKnowledgeDocumentController {

    private final AiKnowledgeDocumentService aiKnowledgeDocumentService;

    @PostMapping
    @ApiOperation("新增知识文档")
    public Result<Long> create(@org.springframework.web.bind.annotation.RequestBody AiKnowledgeDocumentDTO dto) {
        return Result.success(aiKnowledgeDocumentService.createDocument(dto));
    }

    @PutMapping("/{id}")
    @ApiOperation("修改知识文档")
    public Result update(@PathVariable Long id,
                         @org.springframework.web.bind.annotation.RequestBody AiKnowledgeDocumentDTO dto) {
        aiKnowledgeDocumentService.updateDocument(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除知识文档")
    public Result delete(@PathVariable Long id) {
        aiKnowledgeDocumentService.deleteDocument(id);
        return Result.success();
    }

    @GetMapping("/list")
    @ApiOperation("查询知识文档列表")
    public Result<List<AiKnowledgeDocument>> list(Integer status, String category) {
        return Result.success(aiKnowledgeDocumentService.listDocuments(status, category));
    }

    @PostMapping("/{id}/index")
    @ApiOperation("同步单篇文档到向量库")
    public Result index(@PathVariable Long id) {
        aiKnowledgeDocumentService.indexDocument(id);
        return Result.success();
    }

    @PostMapping("/rebuild")
    @ApiOperation("从MySQL重建向量索引")
    public Result rebuild() {
        aiKnowledgeDocumentService.rebuildVectorIndex();
        return Result.success();
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation("导入txt或markdown知识文档")
    public Result<Long> importTextFile(@RequestPart("file") MultipartFile file,
                                       @RequestParam(required = false) String category,
                                       @RequestParam(required = false) String question) throws Exception {
        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
        AiKnowledgeDocumentDTO dto = new AiKnowledgeDocumentDTO();
        dto.setTitle(file.getOriginalFilename());
        dto.setCategory(category);
        dto.setQuestion(question);
        dto.setContent(content);
        dto.setSourceType("file");
        return Result.success(aiKnowledgeDocumentService.createDocument(dto));
    }
}

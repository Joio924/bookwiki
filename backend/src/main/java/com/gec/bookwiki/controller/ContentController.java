package com.gec.bookwiki.controller;

import com.gec.bookwiki.resp.CommonResp;
import com.gec.bookwiki.service.IContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 文档内容 前端控制器
 * </p>
 *
 * @author hc
 * @since 2026-10-16
 */
@RestController
@RequestMapping("/content")
public class ContentController {

    @Autowired
    private IContentService contentService;

    /**
     * 根据文档id查询文档内容（富文本html）
     */
    @GetMapping("/findContent/{id}")
    public CommonResp findContent(@PathVariable Long id) {
        CommonResp<String> resp = new CommonResp<>();
        String content = contentService.findContent(id);
        resp.setContent(content);
        return resp;
    }
}

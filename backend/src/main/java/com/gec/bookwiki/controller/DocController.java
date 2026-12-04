package com.gec.bookwiki.controller;

import com.gec.bookwiki.req.DocQueryReq;
import com.gec.bookwiki.req.DocSaveReq;
import com.gec.bookwiki.resp.CommonResp;
import com.gec.bookwiki.resp.DocQueryResp;
import com.gec.bookwiki.resp.PageResp;
import com.gec.bookwiki.service.IDocService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 文档 前端控制器
 * </p>
 *
 * @author hc
 * @since 2026-10-16
 */
@RestController
@RequestMapping("/doc")
public class DocController {

    @Autowired
    private IDocService docService;

    /**
     * 查询所有文档（不分页，前端递归成树形结构）
     */
    @GetMapping("/all")
    public CommonResp all() {
        CommonResp<List<DocQueryResp>> resp = new CommonResp<>(true, "查询成功", null);
        List<DocQueryResp> list = docService.all();
        resp.setContent(list);
        return resp;
    }

    /**
     * 分页条件查询文档
     */
    @GetMapping("/list")
    public CommonResp list(@Valid DocQueryReq req) {
        CommonResp<PageResp<DocQueryResp>> resp = new CommonResp<>(true, "查询成功", null);
        PageResp<DocQueryResp> pageResp = docService.listByname(req);
        resp.setContent(pageResp);
        return resp;
    }

    /**
     * 新增或编辑文档（id为空新增，id不为空编辑）
     */
    @PostMapping("/save")
    public CommonResp save(@Valid @RequestBody DocSaveReq req) {
        CommonResp resp = new CommonResp<>(true, "成功", null);
        docService.save(req);
        return resp;
    }

    /**
     * 删除单个文档
     */
    @DeleteMapping("/delete/{id}")
    public CommonResp delete(@PathVariable Long id) {
        CommonResp resp = new CommonResp<>(true, "删除成功", null);
        docService.delete(id);
        return resp;
    }

    /**
     * 批量删除文档（前端递归出整根树枝的所有id）
     */
    @GetMapping("/remove")
    public CommonResp remove(@RequestParam("ids") List<Long> ids) {
        CommonResp resp = new CommonResp<>(true, "删除成功", null);
        docService.delete(ids);
        return resp;
    }

    /**
     * 根据电子书id查询该电子书的所有文档
     */
    @GetMapping("/all/{ebookId}")
    public CommonResp allByEbookId(@PathVariable Long ebookId) {
        CommonResp<List<DocQueryResp>> resp = new CommonResp<>(true, "查询成功", null);
        List<DocQueryResp> list = docService.allbyEbookId(ebookId);
        resp.setContent(list);
        return resp;
    }

    /**
     * 文档点赞（点赞数+1）
     */
    @GetMapping("/vote/{id}")
    public CommonResp vote(@PathVariable Long id) {
        CommonResp resp = new CommonResp<>(true, "点赞成功", null);
        docService.vote(id);
        return resp;
    }
}

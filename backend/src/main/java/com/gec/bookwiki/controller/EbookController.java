package com.gec.bookwiki.controller;

import com.gec.bookwiki.req.EbookQueryReq;
import com.gec.bookwiki.req.EbookSaveReq;
import com.gec.bookwiki.resp.CommonResp;
import com.gec.bookwiki.resp.EbookQueryResp;
import com.gec.bookwiki.resp.PageResp;
import com.gec.bookwiki.service.IEbookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 电子书 前端控制器
 * </p>
 *
 * @author hc
 * @since 2026-10-13
 */
@RestController
@RequestMapping("/ebook")
public class EbookController {


    @Autowired
    private IEbookService ebookService;

    /**
     * 分页条件查询电子书列表
     */
    @GetMapping("/list")
    public CommonResp list(EbookQueryReq req) {
        CommonResp<PageResp<EbookQueryResp>> resp = new CommonResp<>(true, "查询成功", null);
        PageResp<EbookQueryResp> pageResp = ebookService.listByname(req);
        resp.setContent(pageResp);
        return resp;
    }

    /**
     * 新增或编辑电子书（id为空新增，id不为空编辑）
     */
    @PostMapping("/save")
    public CommonResp save(@RequestBody EbookSaveReq req) {
        CommonResp resp = new CommonResp<>(true, "成功", null);
        ebookService.save(req);
        return resp;
    }

    /**
     * 删除电子书
     */
    @DeleteMapping("/delete/{id}")
    public CommonResp delete(@PathVariable Long id) {
        CommonResp resp = new CommonResp<>();
        ebookService.delete(id);
        return resp;
    }
}

package com.gec.bookwiki.controller;

import com.gec.bookwiki.req.CategorySaveReq;
import com.gec.bookwiki.resp.CategoryQueryResp;
import com.gec.bookwiki.resp.CommonResp;
import com.gec.bookwiki.service.ICategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 分类 前端控制器
 * </p>
 *
 * @author hc
 * @since 2026-10-13
 */
@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private ICategoryService categoryService;

    /**
     * 查询全部分类（不分页，前端递归成树形结构展示）
     */
    @GetMapping("/all")
    public CommonResp all() {
        CommonResp<List<CategoryQueryResp>> resp = new CommonResp<>(true, "查询成功", null);
        List<CategoryQueryResp> list = categoryService.all();
        resp.setContent(list);
        return resp;
    }

    /**
     * 新增或编辑分类（id为空新增，id不为空编辑）
     */
    @PostMapping("/save")
    public CommonResp save(@RequestBody CategorySaveReq req) {
        CommonResp resp = new CommonResp<>(true, "成功", null);
        categoryService.save(req);
        return resp;
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/delete/{id}")
    public CommonResp delete(@PathVariable Long id) {
        CommonResp resp = new CommonResp<>(true, "删除成功", null);
        categoryService.delete(id);
        return resp;
    }
}

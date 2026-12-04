package com.gec.bookwiki.service;

import com.gec.bookwiki.entity.Category;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gec.bookwiki.req.CategorySaveReq;
import com.gec.bookwiki.resp.CategoryQueryResp;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author hc
 * @since 2026-10-13
 */
public interface ICategoryService extends IService<Category> {

    /**
     * 查询所有分类（不分页，按sort排序），前端递归成树形结构
     */
    List<CategoryQueryResp> all();

    /**
     * 新增或编辑分类（id为空新增，id不为空编辑）
     */
    void save(CategorySaveReq req);

    /**
     * 删除分类
     */
    void delete(Long id);
}

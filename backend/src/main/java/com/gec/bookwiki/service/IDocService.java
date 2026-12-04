package com.gec.bookwiki.service;

import com.gec.bookwiki.entity.Doc;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gec.bookwiki.req.DocQueryReq;
import com.gec.bookwiki.req.DocSaveReq;
import com.gec.bookwiki.resp.DocQueryResp;
import com.gec.bookwiki.resp.PageResp;

import java.util.List;

/**
 * <p>
 * 文档 服务类
 * </p>
 *
 * @author hc
 * @since 2026-10-16
 */
public interface IDocService extends IService<Doc> {

    /**
     * 分页条件查询文档
     */
    PageResp<DocQueryResp> listByname(DocQueryReq req);

    /**
     * 新增或编辑文档（同时保存文档及内容）
     */
    void save(DocSaveReq req);

    /**
     * 删除单个文档
     */
    void delete(Long id);

    /**
     * 批量删除文档（含子节点）
     */
    void delete(List<Long> ids);

    /**
     * 查询所有文档（不分页，按sort排序），前端递归成树形结构
     */
    List<DocQueryResp> all();

    /**
     * 根据电子书id查询该电子书的所有文档
     */
    List<DocQueryResp> allbyEbookId(Long ebookId);

    /**
     * 文档点赞（点赞数+1）
     */
    void vote(Long id);

    /**
     * 定时批量更新电子书信息（doc_count/view_count/vote_count 汇总该电子书下所有文档）
     */
    void updateEbookInfo();
}

package com.gec.bookwiki.service;

import com.gec.bookwiki.entity.Ebook;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gec.bookwiki.req.EbookQueryReq;
import com.gec.bookwiki.req.EbookSaveReq;
import com.gec.bookwiki.resp.EbookQueryResp;
import com.gec.bookwiki.resp.PageResp;

/**
 * <p>
 * 电子书 服务类
 * </p>
 *
 * @author hc
 * @since 2026-10-13
 */
public interface IEbookService extends IService<Ebook> {

    /**
     * 分页条件查询电子书
     */
    PageResp<EbookQueryResp> listByname(EbookQueryReq req);

    /**
     * 新增或编辑电子书
     */
    void save(EbookSaveReq req);

    /**
     * 删除电子书
     */
    void delete(Long id);
}

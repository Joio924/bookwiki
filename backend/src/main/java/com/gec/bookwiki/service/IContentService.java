package com.gec.bookwiki.service;

import com.gec.bookwiki.entity.Content;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 文档内容 服务类
 * </p>
 *
 * @author hc
 * @since 2026-10-16
 */
public interface IContentService extends IService<Content> {

    /**
     * 根据文档id查询文档内容
     */
    String findContent(Long id);
}

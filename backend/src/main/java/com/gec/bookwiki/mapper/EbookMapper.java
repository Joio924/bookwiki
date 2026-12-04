package com.gec.bookwiki.mapper;

import com.gec.bookwiki.entity.Ebook;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 电子书 Mapper 接口
 * </p>
 *
 * @author hc
 * @since 2026-10-13
 */
public interface EbookMapper extends BaseMapper<Ebook> {

    /**
     * 电子书阅读数+1
     */
    void increaseViewCount(Long ebookId);
}

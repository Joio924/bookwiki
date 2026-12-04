package com.gec.bookwiki.mapper;

import com.gec.bookwiki.entity.Doc;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 文档 Mapper 接口
 * </p>
 *
 * @author hc
 * @since 2026-10-16
 */
public interface DocMapper extends BaseMapper<Doc> {

    /**
     * 文档阅读数+1
     */
    void increaseViewCount(Long id);

    /**
     * 文档点赞数+1
     */
    void increaseVoteCount(Long id);

    /**
     * 定时批量更新电子书信息（doc_count/view_count/vote_count 取该电子书下所有文档的统计值）
     */
    void updateEbookInfo();
}

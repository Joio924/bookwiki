package com.gec.bookwiki.mapper;

import com.gec.bookwiki.entity.EbookSnapshot;
import com.gec.bookwiki.resp.StatisticResp;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author hc
 * @since 2026-10-13
 */
public interface EbookSnapshotMapper extends BaseMapper<EbookSnapshot> {

    /**
     * 生成电子书快照：插入今日记录 + 更新总量 + 更新增量
     */
    void genSnapshot();

    /**
     * 首页统计：近两天（昨天、今天）的总阅读数/总点赞数/阅读增量/点赞增量
     */
    List<StatisticResp> getStatistic();

    /**
     * 30天趋势：最近30天每天的阅读增量/点赞增量
     */
    List<StatisticResp> get30Statistic();
}

package com.gec.bookwiki.service;

import com.gec.bookwiki.entity.EbookSnapshot;
import com.gec.bookwiki.resp.StatisticResp;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author hc
 * @since 2026-10-13
 */
public interface IEbookSnapshotService extends IService<EbookSnapshot> {

    /**
     * 生成今日电子书快照（定时任务调用）
     */
    void genSnapshot();

    /**
     * 首页统计数值（昨天、今天汇总）
     */
    List<StatisticResp> getStatistic();

    /**
     * 30天阅读/点赞趋势
     */
    List<StatisticResp> get30Statistic();
}

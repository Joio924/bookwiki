package com.gec.bookwiki.controller;

import com.gec.bookwiki.resp.CommonResp;
import com.gec.bookwiki.resp.StatisticResp;
import com.gec.bookwiki.service.IEbookSnapshotService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 *  电子书快照统计 前端控制器
 * </p>
 *
 * @author hc
 * @since 2026-10-13
 */
@RestController
@RequestMapping("/ebookSnapshot")
public class EbookSnapshotController {

    @Resource
    private IEbookSnapshotService ebookSnapshotService;

    /**
     * 首页统计数值：总阅读数/总点赞数/今日阅读数/今日点赞数/预计阅读数/增长率
     */
    @GetMapping("/getStatistic")
    public CommonResp getStatistic() {
        List<StatisticResp> statisticResp = ebookSnapshotService.getStatistic();
        CommonResp<List<StatisticResp>> commonResp = new CommonResp<>(true, "查询成功", null);
        commonResp.setContent(statisticResp);
        return commonResp;
    }

    /**
     * 30天阅读/点赞趋势图数据
     */
    @GetMapping("/get30Statistic")
    public CommonResp get30Statistic() {
        List<StatisticResp> statisticResp = ebookSnapshotService.get30Statistic();
        CommonResp<List<StatisticResp>> commonResp = new CommonResp<>(true, "查询成功", null);
        commonResp.setContent(statisticResp);
        return commonResp;
    }
}

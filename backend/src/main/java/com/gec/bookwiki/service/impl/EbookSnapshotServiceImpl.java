package com.gec.bookwiki.service.impl;

import com.gec.bookwiki.entity.EbookSnapshot;
import com.gec.bookwiki.mapper.EbookSnapshotMapper;
import com.gec.bookwiki.resp.StatisticResp;
import com.gec.bookwiki.service.IEbookSnapshotService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author hc
 * @since 2026-10-13
 */
@Service
public class EbookSnapshotServiceImpl extends ServiceImpl<EbookSnapshotMapper, EbookSnapshot> implements IEbookSnapshotService {

    @Override
    public void genSnapshot() {
        this.baseMapper.genSnapshot();
    }

    @Override
    public List<StatisticResp> getStatistic() {
        return this.baseMapper.getStatistic();
    }

    @Override
    public List<StatisticResp> get30Statistic() {
        return this.baseMapper.get30Statistic();
    }
}

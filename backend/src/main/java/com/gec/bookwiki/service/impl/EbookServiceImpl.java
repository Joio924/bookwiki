package com.gec.bookwiki.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gec.bookwiki.entity.Ebook;
import com.gec.bookwiki.mapper.EbookMapper;
import com.gec.bookwiki.req.EbookQueryReq;
import com.gec.bookwiki.req.EbookSaveReq;
import com.gec.bookwiki.resp.EbookQueryResp;
import com.gec.bookwiki.resp.PageResp;
import com.gec.bookwiki.service.IEbookService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gec.bookwiki.utils.CopyUtil;
import com.gec.bookwiki.utils.SnowFlake;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 电子书 服务实现类
 * </p>
 *
 * @author hc
 * @since 2026-10-13
 */
@Service
public class EbookServiceImpl extends ServiceImpl<EbookMapper, Ebook> implements IEbookService {

    @Autowired
    private SnowFlake snowFlake;

    @Override
    public PageResp<EbookQueryResp> listByname(EbookQueryReq req) {

        QueryWrapper<Ebook> queryWrapper = new QueryWrapper<Ebook>();
        //第一个参数：布尔类型，为true时才将条件拼接到sql中；name不为空则拼接name的like查询条件
        queryWrapper.like(StringUtils.isNotBlank(req.getName()), "name", req.getName());
        queryWrapper.eq(ObjectUtils.isNotEmpty(req.getCategory2Id()), "category2_id", req.getCategory2Id());

        //分页参数保护：页码和每页条数不能小于1
        int page = req.getPage() > 0 ? req.getPage() : 1;
        int size = req.getSize() > 0 ? req.getSize() : 10;
        //创建分页对象
        Page<Ebook> pageObj = new Page<>(page, size);
        pageObj = this.baseMapper.selectPage(pageObj, queryWrapper);

        List<EbookQueryResp> resps = CopyUtil.copyList(pageObj.getRecords(), EbookQueryResp.class);
        //创建返回对象
        PageResp<EbookQueryResp> pageResp = new PageResp<>();
        pageResp.setList(resps);
        pageResp.setTotal(pageObj.getTotal());
        return pageResp;
    }

    @Override
    public void save(EbookSaveReq req) {
        Ebook ebook = CopyUtil.copy(req, Ebook.class);
        if (ObjectUtils.isEmpty(req.getId())) {
            // 新增：雪花算法生成id
            long id = snowFlake.nextId();
            ebook.setId(id);
            this.baseMapper.insert(ebook);
        } else {
            // 编辑
            this.baseMapper.updateById(ebook);
        }
    }

    @Override
    public void delete(Long id) {
        this.baseMapper.deleteById(id);
    }
}

package com.gec.bookwiki.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gec.bookwiki.entity.Content;
import com.gec.bookwiki.entity.Doc;
import com.gec.bookwiki.exception.BusinessException;
import com.gec.bookwiki.exception.BusinessExceptionCode;
import com.gec.bookwiki.mapper.DocMapper;
import com.gec.bookwiki.mapper.EbookMapper;
import com.gec.bookwiki.req.DocQueryReq;
import com.gec.bookwiki.req.DocSaveReq;
import com.gec.bookwiki.resp.DocQueryResp;
import com.gec.bookwiki.resp.PageResp;
import com.gec.bookwiki.service.IContentService;
import com.gec.bookwiki.service.IDocService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gec.bookwiki.utils.CopyUtil;
import com.gec.bookwiki.utils.RedisUtil;
import com.gec.bookwiki.utils.RequestContext;
import com.gec.bookwiki.utils.SnowFlake;
import com.gec.bookwiki.websocket.WsServiceAsync;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 文档 服务实现类
 * </p>
 *
 * @author hc
 * @since 2026-10-16
 */
@Service
public class DocServiceImpl extends ServiceImpl<DocMapper, Doc> implements IDocService {

    private static final Logger LOG = LoggerFactory.getLogger(DocServiceImpl.class);

    @Autowired
    private SnowFlake snowFlake;

    @Autowired
    IContentService contentService;

    @Autowired
    private EbookMapper ebookMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private WsServiceAsync wsServiceAsync;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Override
    public PageResp<DocQueryResp> listByname(DocQueryReq req) {

        QueryWrapper<Doc> queryWrapper = new QueryWrapper<Doc>();
        //第一个参数：布尔类型，为true时才将条件拼接到sql中；name不为空则拼接name的like查询条件
        queryWrapper.like(StringUtils.isNotBlank(req.getName()), "name", req.getName());
        //创建分页对象
        Page<Doc> page = new Page<>(req.getPage(), req.getSize());
        page = this.baseMapper.selectPage(page, queryWrapper);

        List<DocQueryResp> resps = CopyUtil.copyList(page.getRecords(), DocQueryResp.class);
        //创建返回对象
        PageResp<DocQueryResp> pageResp = new PageResp<>();
        pageResp.setList(resps);
        pageResp.setTotal(page.getTotal());
        return pageResp;
    }

    @Override
    public void save(DocSaveReq req) {
        Doc doc = CopyUtil.copy(req, Doc.class);
        Content content = CopyUtil.copy(req, Content.class);
        if (ObjectUtils.isEmpty(req.getId())) {
            // 新增文档
            long id = snowFlake.nextId();
            doc.setId(id);
            doc.setViewCount(0);//默认查看点赞为0
            doc.setVoteCount(0);
            this.baseMapper.insert(doc);

            //新增内容
            content.setId(id);
            contentService.save(content);
        } else {
            // 更新文档
            this.baseMapper.updateById(doc);
            boolean b = contentService.updateById(content);//更新内容
            if (!b) {//根据id更新失败,执行新增功能
                contentService.save(content);
            }
        }
    }

    @Override
    public void delete(Long id) {
        this.baseMapper.deleteById(id);
    }

    @Override
    public void delete(List<Long> ids) {
        this.baseMapper.deleteBatchIds(ids);
    }

    @Override
    public List<DocQueryResp> all() {
        List<Doc> docs = this.baseMapper.selectList(new QueryWrapper<Doc>().orderByAsc("sort"));
        return CopyUtil.copyList(docs, DocQueryResp.class);
    }

    @Override
    public List<DocQueryResp> allbyEbookId(Long ebookId) {
        //该电子书阅读数+1
        ebookMapper.increaseViewCount(ebookId);
        QueryWrapper<Doc> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("ebook_id", ebookId).orderByAsc("sort");
        List<Doc> doclist = this.baseMapper.selectList(queryWrapper);
        // 列表复制
        return CopyUtil.copyList(doclist, DocQueryResp.class);
    }

    @Override
    public void vote(Long id) {

        //key为  DOC_VOTE_123123123_0:0:0:0:0:0:0:1（文档id+远程ip），一天内同一ip只能点赞一次
        String key = "DOC_VOTE_" + id + "_" + RequestContext.getRemoteAddr();
        if (redisUtil.validateRepeat(key, 3600 * 24)) {
            this.baseMapper.increaseVoteCount(id);
        } else {
            throw new BusinessException(BusinessExceptionCode.VOTE_REPEAT);
        }

        //查询点赞文档信息，发送点赞通知消息到消息队列（点赞业务与通知完全解耦）
        Doc doc = this.baseMapper.selectById(id);
        if (doc == null) {
            // 文档可能已被删除：不抛 500，只是没有可通知的对象
            LOG.warn("点赞的文档不存在，id={}", id);
            return;
        }
        String notice = "【" + doc.getName() + "】被点赞！";
        //参数1 发送队列 参数2消息内容
        //MQ 只是"通知"的异步通道：本地/单机部署没有 broker 时不应该让点赞整体失败，
        //因此这里捕获异常并降级为直接走 WebSocket 推送，保证核心业务（点赞数累加）照常完成。
        try {
            rocketMQTemplate.convertAndSend("VOTE_TOPIC", notice);
        } catch (Exception e) {
            LOG.warn("消息队列不可用，点赞通知降级为直连 WebSocket 推送：{}", e.getMessage());
            try {
                wsServiceAsync.sendInfo(notice);
            } catch (Exception ignored) {
                LOG.warn("WebSocket 推送失败，通知已丢弃：{}", notice);
            }
        }
    }

    @Override
    public void updateEbookInfo() {
        this.baseMapper.updateEbookInfo();
    }
}

package com.gec.bookwiki.service.impl;

import com.gec.bookwiki.entity.Content;
import com.gec.bookwiki.mapper.ContentMapper;
import com.gec.bookwiki.mapper.DocMapper;
import com.gec.bookwiki.service.IContentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 文档内容 服务实现类
 * </p>
 *
 * @author hc
 * @since 2026-10-16
 */
@Service
public class ContentServiceImpl extends ServiceImpl<ContentMapper, Content> implements IContentService {

    @Autowired
    private DocMapper docMapper;

    @Override
    public String findContent(Long id) {
        Content content = this.baseMapper.selectById(id);
        //每次访问文档，文档阅读数+1
        docMapper.increaseViewCount(id);
        if (content != null) {
            return content.getContent();
        }
        return null;
    }
}

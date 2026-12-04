package com.gec.bookwiki.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gec.bookwiki.entity.Ebook;
import com.gec.bookwiki.entity.Favorite;
import com.gec.bookwiki.mapper.EbookMapper;
import com.gec.bookwiki.mapper.FavoriteMapper;
import com.gec.bookwiki.resp.CommonResp;
import com.gec.bookwiki.resp.EbookQueryResp;
import com.gec.bookwiki.utils.CopyUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 电子书收藏：普通用户和管理员都能用
 */
@RestController
@RequestMapping("/favorite")
public class FavoriteController {

    private static final Logger LOG = LoggerFactory.getLogger(FavoriteController.class);

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private EbookMapper ebookMapper;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 从请求头 token 解析当前登录用户 id（登录拦截器已保证 token 有效）
     */
    private Long currentUserId(HttpServletRequest request) {
        String token = request.getHeader("token");
        Object cached = redisTemplate.opsForValue().get(token);
        if (cached == null) {
            return null;
        }
        JSONObject user = JSONObject.parseObject(cached.toString());
        Object id = user.get("id");
        return id == null ? null : Long.valueOf(id.toString());
    }

    /**
     * 当前用户收藏的电子书列表（按收藏时间倒序）
     */
    @GetMapping("/list")
    public CommonResp<List<EbookQueryResp>> list(HttpServletRequest request) {
        CommonResp<List<EbookQueryResp>> resp = new CommonResp<>(true, "查询成功", null);
        Long userId = currentUserId(request);
        if (userId == null) {
            resp.setContent(Collections.emptyList());
            return resp;
        }
        QueryWrapper<Favorite> wrapper = new QueryWrapper<Favorite>()
                .eq("user_id", userId)
                .orderByDesc("create_time");
        List<Favorite> favorites = favoriteMapper.selectList(wrapper);
        if (favorites.isEmpty()) {
            resp.setContent(Collections.emptyList());
            return resp;
        }
        List<Long> ebookIds = favorites.stream().map(Favorite::getEbookId).collect(Collectors.toList());
        List<Ebook> ebooks = ebookMapper.selectBatchIds(ebookIds);
        // 按收藏顺序返回
        List<EbookQueryResp> result = new ArrayList<>();
        for (Favorite favorite : favorites) {
            ebooks.stream()
                    .filter(e -> e.getId().equals(favorite.getEbookId()))
                    .findFirst()
                    .ifPresent(e -> result.add(CopyUtil.copy(e, EbookQueryResp.class)));
        }
        resp.setContent(result);
        return resp;
    }

    /**
     * 当前用户收藏的电子书 id 列表（首页卡片用来点亮小心心）
     */
    @GetMapping("/ids")
    public CommonResp<List<Long>> ids(HttpServletRequest request) {
        CommonResp<List<Long>> resp = new CommonResp<>(true, "查询成功", null);
        Long userId = currentUserId(request);
        if (userId == null) {
            resp.setContent(Collections.emptyList());
            return resp;
        }
        List<Favorite> favorites = favoriteMapper.selectList(new QueryWrapper<Favorite>().eq("user_id", userId));
        resp.setContent(favorites.stream().map(Favorite::getEbookId).collect(Collectors.toList()));
        return resp;
    }

    /**
     * 收藏 / 取消收藏，返回操作后的状态：true=已收藏
     */
    @PostMapping("/toggle")
    public CommonResp<Boolean> toggle(@RequestBody JSONObject body, HttpServletRequest request) {
        Long userId = currentUserId(request);
        if (userId == null) {
            return new CommonResp<>(false, "请先登录", false);
        }
        Long ebookId = body.getLong("ebookId");
        if (ebookId == null) {
            return new CommonResp<>(false, "缺少 ebookId", false);
        }
        QueryWrapper<Favorite> wrapper = new QueryWrapper<Favorite>()
                .eq("user_id", userId)
                .eq("ebook_id", ebookId);
        Favorite exists = favoriteMapper.selectOne(wrapper);
        if (exists != null) {
            favoriteMapper.deleteById(exists.getId());
            LOG.info("用户 {} 取消收藏电子书 {}", userId, ebookId);
            return new CommonResp<>(true, "已取消收藏", false);
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setEbookId(ebookId);
        favoriteMapper.insert(favorite);
        LOG.info("用户 {} 收藏电子书 {}", userId, ebookId);
        return new CommonResp<>(true, "收藏成功", true);
    }
}

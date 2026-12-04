package com.gec.bookwiki.controller;

import com.alibaba.fastjson.JSONObject;
import com.gec.bookwiki.req.UserLoginReq;
import com.gec.bookwiki.req.UserQueryReq;
import com.gec.bookwiki.req.UserResetPasswordReq;
import com.gec.bookwiki.req.UserSaveReq;
import com.gec.bookwiki.resp.CommonResp;
import com.gec.bookwiki.resp.PageResp;
import com.gec.bookwiki.resp.UserLoginResp;
import com.gec.bookwiki.resp.UserQueryResp;
import com.gec.bookwiki.service.IUserService;
import com.gec.bookwiki.utils.SnowFlake;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 用户 前端控制器
 * </p>
 *
 * @author hc
 * @since 2026-10-19
 */
@RestController
@RequestMapping("/user")
public class UserController {

    private static final Logger LOG = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private IUserService userService;

    @Autowired
    private SnowFlake snowFlake;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 分页条件查询用户
     */
    @GetMapping("/list")
    public CommonResp list(@Valid UserQueryReq req) {
        CommonResp<PageResp<UserQueryResp>> resp = new CommonResp<>(true, "查询成功", null);
        PageResp<UserQueryResp> pageResp = userService.listByname(req);
        resp.setContent(pageResp);
        return resp;
    }

    /**
     * 新增或编辑用户（密码md5加密存储）
     */
    @PostMapping("/save")
    public CommonResp save(@Valid @RequestBody UserSaveReq req) {
        req.setPassword(DigestUtils.md5DigestAsHex(req.getPassword().getBytes()));
        CommonResp resp = new CommonResp<>(true, "成功", null);
        userService.save(req);
        return resp;
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/delete/{id}")
    public CommonResp delete(@PathVariable Long id) {
        CommonResp resp = new CommonResp<>(true, "删除成功", null);
        userService.delete(id);
        return resp;
    }

    /**
     * 重置密码（密码md5加密存储）
     */
    @PostMapping("/resetPassword")
    public CommonResp resetPassword(@Valid @RequestBody UserResetPasswordReq req) {
        req.setPassword(DigestUtils.md5DigestAsHex(req.getPassword().getBytes()));
        CommonResp resp = new CommonResp<>(true, "成功", null);
        userService.resetPassword(req);
        return resp;
    }

    /**
     * 登录：校验用户名密码，成功后生成token并放入redis
     */
    @PostMapping("/login")
    public CommonResp login(@Valid @RequestBody UserLoginReq req) {
        req.setPassword(DigestUtils.md5DigestAsHex(req.getPassword().getBytes()));
        CommonResp<UserLoginResp> resp = new CommonResp<>(true, "登录成功", null);
        UserLoginResp userLoginResp = userService.login(req);

        Long token = snowFlake.nextId();
        LOG.info("生成单点登录token：{}，并放入redis中", token);
        userLoginResp.setToken(token.toString());
        // 将用户信息转成json字符串存入redis，有效期24小时
        redisTemplate.opsForValue().set(token.toString(), JSONObject.toJSONString(userLoginResp), 3600 * 24, TimeUnit.SECONDS);

        resp.setContent(userLoginResp);
        return resp;
    }

    /**
     * 退出登录：删除redis中存储的token
     */
    @GetMapping("/logout/{token}")
    public CommonResp logout(@PathVariable String token) {
        CommonResp resp = new CommonResp<>(true, "退出成功", null);
        redisTemplate.delete(token);
        LOG.info("从redis中删除token: {}", token);
        return resp;
    }
}

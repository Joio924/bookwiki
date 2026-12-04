package com.gec.bookwiki.service;

import com.gec.bookwiki.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gec.bookwiki.req.UserLoginReq;
import com.gec.bookwiki.req.UserQueryReq;
import com.gec.bookwiki.req.UserResetPasswordReq;
import com.gec.bookwiki.req.UserSaveReq;
import com.gec.bookwiki.resp.PageResp;
import com.gec.bookwiki.resp.UserLoginResp;
import com.gec.bookwiki.resp.UserQueryResp;

/**
 * <p>
 * 用户 服务类
 * </p>
 *
 * @author hc
 * @since 2026-10-19
 */
public interface IUserService extends IService<User> {

    /**
     * 分页条件查询用户（昵称或登录名模糊查询）
     */
    PageResp<UserQueryResp> listByname(UserQueryReq req);

    /**
     * 新增或编辑用户（新增时校验登录名是否重复）
     */
    void save(UserSaveReq req);

    /**
     * 删除用户
     */
    void delete(Long id);

    /**
     * 登录校验：用户名密码正确则返回用户信息
     */
    UserLoginResp login(UserLoginReq req);

    /**
     * 重置密码
     */
    void resetPassword(UserResetPasswordReq req);
}

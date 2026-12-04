package com.gec.bookwiki.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gec.bookwiki.entity.User;
import com.gec.bookwiki.exception.BusinessException;
import com.gec.bookwiki.exception.BusinessExceptionCode;
import com.gec.bookwiki.mapper.UserMapper;
import com.gec.bookwiki.req.UserLoginReq;
import com.gec.bookwiki.req.UserQueryReq;
import com.gec.bookwiki.req.UserResetPasswordReq;
import com.gec.bookwiki.req.UserSaveReq;
import com.gec.bookwiki.resp.PageResp;
import com.gec.bookwiki.resp.UserLoginResp;
import com.gec.bookwiki.resp.UserQueryResp;
import com.gec.bookwiki.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gec.bookwiki.utils.CopyUtil;
import com.gec.bookwiki.utils.SnowFlake;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 用户 服务实现类
 * </p>
 *
 * @author hc
 * @since 2026-10-19
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    private static final Logger LOG = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private SnowFlake snowFlake;

    @Override
    public PageResp<UserQueryResp> listByname(UserQueryReq req) {

        QueryWrapper<User> queryWrapper = new QueryWrapper<User>();
        //第一个参数：布尔类型，为true时才将条件拼接到sql中；name不为空则拼接name的like查询条件
        queryWrapper.like(StringUtils.isNotBlank(req.getName()), "name", req.getName());
        queryWrapper.or().like(StringUtils.isNotBlank(req.getLoginName()), "login_name", req.getLoginName());
        //创建分页对象
        Page<User> page = new Page<>(req.getPage(), req.getSize());
        page = this.baseMapper.selectPage(page, queryWrapper);

        List<UserQueryResp> resps = CopyUtil.copyList(page.getRecords(), UserQueryResp.class);
        //创建返回对象
        PageResp<UserQueryResp> pageResp = new PageResp<>();
        pageResp.setList(resps);
        pageResp.setTotal(page.getTotal());
        return pageResp;
    }

    @Override
    public void save(UserSaveReq req) {
        User user = CopyUtil.copy(req, User.class);
        if (ObjectUtils.isEmpty(req.getId())) {
            //判断用户名是否已经存在
            User one = this.baseMapper.selectOne(new QueryWrapper<User>().eq("login_name", req.getLoginName()));
            if (ObjectUtils.isEmpty(one)) {
                // 新增
                long id = snowFlake.nextId();
                user.setId(id);
                this.baseMapper.insert(user);
            } else {
                throw new BusinessException(BusinessExceptionCode.USER_LOGIN_NAME_EXIST);
            }
        } else {
            // 更新
            user.setLoginName(null);//避免绕过前端 修改登录名
            user.setPassword(null);//编辑时不修改密码（null字段updateById不更新）
            this.baseMapper.updateById(user);
        }
    }

    @Override
    public void delete(Long id) {
        this.baseMapper.deleteById(id);
    }

    @Override
    public UserLoginResp login(UserLoginReq req) {
        //1.根据用户名查询用户信息
        User user = this.baseMapper.selectOne(new QueryWrapper<User>().eq("login_name", req.getLoginName()));
        if (ObjectUtils.isEmpty(user)) {
            // 用户名不存在
            LOG.info("用户名不存在, {}", req.getLoginName());
            throw new BusinessException(BusinessExceptionCode.LOGIN_USER_ERROR);
        } else {
            if (user.getPassword().equals(req.getPassword())) {
                // 登录成功
                UserLoginResp userLoginResp = CopyUtil.copy(user, UserLoginResp.class);
                return userLoginResp;
            } else {
                // 密码不对
                LOG.info("密码不对, 输入密码：{}, 数据库密码：{}", req.getPassword(), user.getPassword());
                throw new BusinessException(BusinessExceptionCode.LOGIN_USER_ERROR);
            }
        }
    }

    @Override
    public void resetPassword(UserResetPasswordReq req) {
        User user = CopyUtil.copy(req, User.class);
        this.baseMapper.updateById(user);
    }
}

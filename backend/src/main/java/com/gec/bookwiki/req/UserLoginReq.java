package com.gec.bookwiki.req;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;

/**
 * 用户登录参数类
 */
public class UserLoginReq {

    /**
     * 登录名
     */
    @NotEmpty(message = "【用户名】不能为空")
    private String loginName;

    /**
     * 密码（前端md5加密后传输，后端再md5加密比对）
     */
    @NotEmpty(message = "【密码】不能为空")
    @Pattern(regexp = "^(?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z]{6,32}$", message = "【密码】规则不正确")
    private String password;

    public String getLoginName() {
        return loginName;
    }

    public void setLoginName(String loginName) {
        this.loginName = loginName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

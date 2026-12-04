package com.gec.bookwiki.req;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * 用户重置密码参数类
 */
public class UserResetPasswordReq {

    /**
     * 主键
     */
    private Long id;

    /**
     * 新密码（前端md5加密后传输，后端再md5加密存储）
     */
    @NotNull(message = "【密码】不能为空")
    @Pattern(regexp = "^(?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z]{6,32}$", message = "【密码】至少包含 数字和英文，长度6-32")
    private String password;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

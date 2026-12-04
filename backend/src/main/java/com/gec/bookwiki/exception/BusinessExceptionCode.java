package com.gec.bookwiki.exception;

/**
 * 业务异常错误码
 */
public enum BusinessExceptionCode {

    /**
     * 用户名已存在
     */
    USER_LOGIN_NAME_EXIST("登录名已存在"),

    /**
     * 用户名或密码错误
     */
    LOGIN_USER_ERROR("用户名或密码错误"),

    /**
     * 重复点赞
     */
    VOTE_REPEAT("您已点过赞了");

    private String desc;

    BusinessExceptionCode(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}

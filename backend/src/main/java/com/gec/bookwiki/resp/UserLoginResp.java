package com.gec.bookwiki.resp;

/**
 * 用户登录成功后的返回数据对象
 */
public class UserLoginResp {

    private Long id;

    private String loginName;

    private String name;

    /**
     * 角色：admin=管理员，user=普通用户（前端据此决定是否显示管理入口）
     */
    private String role;

    /**
     * token（由前端保存，后续请求放入请求头）
     */
    private String token;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLoginName() {
        return loginName;
    }

    public void setLoginName(String loginName) {
        this.loginName = loginName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}


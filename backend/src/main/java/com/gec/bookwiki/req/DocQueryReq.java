package com.gec.bookwiki.req;

/**
 * 文档查询参数类
 */
public class DocQueryReq extends PageReq {

    /**
     * 名称
     */
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

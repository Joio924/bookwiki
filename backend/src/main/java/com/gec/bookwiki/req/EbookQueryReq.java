package com.gec.bookwiki.req;

public class EbookQueryReq extends PageReq {
    //主键
    private Long id;
    //海洋生物电子书名
    private String name;
    //分类2
    private Long category2Id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getCategory2Id() {
        return category2Id;
    }

    public void setCategory2Id(Long category2Id) {
        this.category2Id = category2Id;
    }
}

package com.gec.bookwiki.resp;

import java.util.List;

/**
 * 分页查询返回对象
 */
public class PageResp<T> {
    //总条数
    private long total;
    //分页数据
    private List<T> list;

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }
}

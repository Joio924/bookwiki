package com.gec.bookwiki.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;

/**
 * <p>
 * 文档内容（大文本单独存表，与doc的id一致）
 * </p>
 *
 * @author hc
 * @since 2026-10-16
 */
public class Content implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 文档id（与doc.id一致）
     */
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /**
     * 内容（富文本html）
     */
    private String content;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public String toString() {
        return "Content{" +
        "id=" + id +
        ", content=" + content +
        "}";
    }
}

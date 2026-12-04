package com.gec.bookwiki.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * 统计报表返回对象：快照表中按日期汇总的数据
 */
@Data
@ToString
public class StatisticResp {

    /**
     * 日期（序列化格式 MM-dd，如 10-22）
     */
    @JsonFormat(pattern = "MM-dd", timezone = "GMT+8")
    private Date date;

    /**
     * 总阅读数
     */
    private int viewCount;

    /**
     * 总点赞数
     */
    private int voteCount;

    /**
     * 今日阅读增长数
     */
    private int viewIncrease;

    /**
     * 今日点赞增长数
     */
    private int voteIncrease;
}

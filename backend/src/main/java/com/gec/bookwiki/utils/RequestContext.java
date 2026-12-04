package com.gec.bookwiki.utils;

import java.io.Serializable;

/**
 * 线程共享类：利用 ThreadLocal 在同一线程内共享数据
 * 这里用于共享用户的远程 IP，方便点赞防重复校验
 */
public class RequestContext implements Serializable {

    private static ThreadLocal<String> remoteAddr = new ThreadLocal<>();

    /**
     * 获取远程IP
     */
    public static String getRemoteAddr() {
        return remoteAddr.get();
    }

    /**
     * 存储远程IP字符串
     */
    public static void setRemoteAddr(String remoteAddr) {
        RequestContext.remoteAddr.set(remoteAddr);
    }

}

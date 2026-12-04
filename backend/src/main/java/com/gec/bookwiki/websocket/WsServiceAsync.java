package com.gec.bookwiki.websocket;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 异步发送 WebSocket 消息类
 * 注意：@Async 只有通过代理（即从其他类调用本类方法）才能生效，
 * 在同一类内部调用 this.sendInfo() 不会异步执行
 */
@Service
public class WsServiceAsync {

    @Resource
    public WebSocketServer webSocketServer;

    @Async
    public void sendInfo(String message) {
        webSocketServer.sendInfo(message);
    }
}

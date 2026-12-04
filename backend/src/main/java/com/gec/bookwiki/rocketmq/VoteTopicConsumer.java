package com.gec.bookwiki.rocketmq;

import com.gec.bookwiki.websocket.WebSocketServer;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 点赞通知消息监听器：消费 VOTE_TOPIC 队列中的消息，通过 WebSocket 推送给前端
 */
@Service//默认分组 topic 监听队列名称
@RocketMQMessageListener(consumerGroup = "default", topic = "VOTE_TOPIC")
public class VoteTopicConsumer implements RocketMQListener<MessageExt> {

    private static final Logger LOG = LoggerFactory.getLogger(VoteTopicConsumer.class);

    @Resource
    public WebSocketServer webSocketServer;

    // 消息处理
    @Override
    public void onMessage(MessageExt messageExt) {
        //获取消息
        byte[] body = messageExt.getBody();
        LOG.info("ROCKETMQ收到消息：{}", new String(body));
        //调用通知方法
        webSocketServer.sendInfo(new String(body));
    }
}

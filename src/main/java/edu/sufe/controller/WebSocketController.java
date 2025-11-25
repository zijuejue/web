package edu.sufe.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class WebSocketController {
    private static final Logger LOG = LoggerFactory.getLogger(WebSocketController.class);
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/hello")
    @SendTo("/topic/greetings")
    public String greeting(String message) throws Exception {
        // 处理收到的消息并广播到订阅的客户端
        LOG.info("收到的信息："+message);
        return "Hello, " + message + "!";
    }

    @MessageMapping("/IP")
    @SendTo("/topic/IP2")
    public String ip(String message) throws Exception {
        // 处理收到的消息并广播到订阅的客户端
        LOG.info("收到的信息："+message);
        return message;
    }

    @MessageMapping("/sendMessage")
    public void sendMessage(String message, Principal principal) {
        String recipient = principal.getName(); // 获取接收者的用户名
        // 处理消息的逻辑
        LOG.info("接受者的用户名："+recipient);
        LOG.info("收到的信息："+message);

        messagingTemplate.convertAndSendToUser(recipient, "/queue/myQueue", message);
    }
}

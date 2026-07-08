package com.sky.websocket;

import org.springframework.stereotype.Component;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Component
@ServerEndpoint("/ws/{sid}")
public class WebSocketServer {

    private static Map<String,Session> map = new HashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("sid") String sid){
        System.out.println("客户端："+sid+"连接成功");
        map.put(sid,session);
    }

    @OnMessage
    public void onMessage(String message,@PathParam("sid")String sid){
        System.out.println("收到来自客户端："+sid+"的消息："+message);
    }

    @OnClose
    public void onClose(@PathParam("sid") String sid) {
        System.out.println("连接断开:" + sid);
        map.remove(sid);
    }

    public void sentTOAllClient(String message)throws Exception{
        Collection<Session> sessions = map.values();
        for(Session session: sessions){
            session.getBasicRemote().sendText(message);
        }
    }

    public void sendToSomebody(String message, String sid)throws Exception{
        Session session = map.get(sid);
        session.getBasicRemote().sendText(message);
    }

}

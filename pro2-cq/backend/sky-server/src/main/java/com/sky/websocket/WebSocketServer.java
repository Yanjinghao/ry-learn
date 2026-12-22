package com.sky.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.OnClose;
import javax.websocket.OnError;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ServerEndpoint("/ws/{sid}")
@Slf4j
public class WebSocketServer {

    /**
     * 当前在线的管理端连接。
     * key 是路径里的 sid，value 是这一次连接的 Session。
     * 连接建立、关闭、推送可能不在同一线程，所以用 ConcurrentHashMap。
     */
    private static final Map<String, Session> sessionMap = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("sid") String sid) {
        sessionMap.put(sid, session);
        log.info("WebSocket 连接建立，sid={}，当前在线={}", sid, sessionMap.size());
    }

    @OnMessage
    public void onMessage(String message, @PathParam("sid") String sid) {
        log.info("收到客户端消息，sid={}，message={}", sid, message);
    }

    @OnClose
    public void onClose(@PathParam("sid") String sid) {
        sessionMap.remove(sid);
        log.info("WebSocket 连接关闭，sid={}，当前在线={}", sid, sessionMap.size());
    }

    @OnError
    public void onError(Session session, Throwable error, @PathParam("sid") String sid) {
        sessionMap.remove(sid);
        log.error("WebSocket 出错，sid={}", sid, error);
    }

    /**
     * 给所有在线管理端发同一条文本。
     * 某个 Session 发送失败时只移除它，不把异常抛给支付/催单接口。
     */
    public static void sendToAllClient(String message) {
        for (Map.Entry<String, Session> entry : sessionMap.entrySet()) {
            Session session = entry.getValue();
            try {
                session.getBasicRemote().sendText(message);
                // 异步发送
                // session.getAsyncRemote().sendText(message);
            } catch (Exception e) {
                sessionMap.remove(entry.getKey());
                log.error("WebSocket 推送失败，已移除 sid={}", entry.getKey(), e);
            }
        }
    }
}
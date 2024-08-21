package scip.controller;

import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
/**
 * @Author lmb
 * @Date 2024/8/14 14:31
 * @Version 1.0
 */

/**
 * @Author lmb
 * @Date 2024/8/12 10:55
 * @Version 1.0
 */
@Component
@ServerEndpoint("/websocket/test")
public class WebSocketServer {
    private static Map<String, Session> onlineSessionClientMap = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session) {
        onlineSessionClientMap.put(session.getId(), session);
        System.out.println("注册了");
    }

    /**
     * 连接关闭调用的方法。由前端<code>socket.close()</code>触发
     *
     * @param sid
     * @param session
     */
    @OnClose
    public void onClose(@PathParam("sid") String sid, Session session) {
        System.out.println("关闭了");
    }

    /**
     * 收到客户端消息后调用的方法。由前端<code>socket.send</code>触发
     * * 当服务端执行toSession.getAsyncRemote().sendText(xxx)后，前端的socket.onmessage得到监听。
     *
     * @param message
     * @param session
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        System.out.println(message);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("sid", "服务端返回："+message);
        session.getAsyncRemote().sendText(jsonObject.toString());
    }

    /**
     * 发生错误调用的方法
     *
     * @param session
     * @param error
     */
    @OnError
    public void onError(Session session, Throwable error) {
        System.out.println("异常了");
    }

}

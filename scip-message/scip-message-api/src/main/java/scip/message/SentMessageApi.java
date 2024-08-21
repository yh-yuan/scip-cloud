package scip.message;

import scip.base.UserInfo;
import scip.message.fallback.SentMessageApiFallback;
import scip.message.model.SentFlowMessageModel;
import scip.message.model.SentMessageForm;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 调用系统消息Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.MESSAGE_SERVER_NAME, fallback = SentMessageApiFallback.class,path = "/MessageAll")
public interface SentMessageApi {

    /**
     * 发送消息
     *
     * @param sentMessageForm
     * @return
     */
    @PostMapping
    void sendMessage(@RequestBody SentMessageForm sentMessageForm);
    /**
     * 发送消息
     *
     * @param flowMessageModel
     * @return
     */
    @PostMapping("/sentMessageByType")
    void sentMessageByType(@RequestBody SentFlowMessageModel flowMessageModel);

    /**
     * 发送消息
     *
     * @param toUserIds 发送用户
     * @param title     标题
     * @param bodyText  内容
     */
    @PostMapping("/sentMessage")
    void sentMessage(@RequestParam("toUserIds") List<String> toUserIds, @RequestParam("title") String title , @RequestParam("bodyText") String bodyText, @RequestBody UserInfo userInfo);

    /**
     * 发送消息
     * @param sentMessageForm  内容
     */
    @PostMapping("/sentMessageByMessageType")
    boolean sentMessageByMessageType(@RequestBody SentMessageForm sentMessageForm);

    @GetMapping("/logoutWS")
    void logoutWebsocketByToken(@RequestParam(name = "token", required = false) String token, @RequestParam(name = "userId", required = false) String userId);
}
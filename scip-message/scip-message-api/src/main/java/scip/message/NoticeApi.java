package scip.message;

import scip.base.ActionResult;
import scip.message.entity.MessageEntity;
import scip.message.fallback.NoticeApiFallback;
import scip.message.model.MessageFlowForm;
import scip.message.model.SentMessageModel;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 调用系统消息Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.MESSAGE_SERVER_NAME, fallback = NoticeApiFallback.class)
public interface NoticeApi {

    /**
     * 列表（通知公告）
     *
     * @return
     */
    @GetMapping("/GetNoticeList")
    List<MessageEntity> getNoticeList();

    /**
     * 发送消息
     * @param sentMessageModel
     * @return
     */
    @PostMapping("/SentMessage")
    void sentMessage(@RequestBody SentMessageModel sentMessageModel);
}

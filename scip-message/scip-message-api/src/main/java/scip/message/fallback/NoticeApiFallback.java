package scip.message.fallback;

import scip.base.ActionResult;
import scip.message.NoticeApi;
import scip.message.entity.MessageEntity;
import scip.message.model.MessageFlowForm;
import scip.message.model.SentMessageModel;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 调用系统消息Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class NoticeApiFallback implements NoticeApi {

    @Override
    public List<MessageEntity> getNoticeList() {
        return null;
    }

    @Override
    public void sentMessage(SentMessageModel sentMessageModel) {

    }
}


package scip.message.fallback;

import scip.base.UserInfo;
import scip.message.SentMessageApi;
import scip.message.model.SentFlowMessageModel;
import scip.message.model.SentMessageForm;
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
public class SentMessageApiFallback implements SentMessageApi {

    @Override
    public void sendMessage(SentMessageForm sentMessageForm) {

    }

    /**
     * 发送消息
     *
     * @param flowMessageModel
     * @return
     */
    @Override
    public void sentMessageByType(SentFlowMessageModel flowMessageModel) {

    }

    @Override
    public void sentMessage(List<String> id, String title , String bodyText, UserInfo userInfo){

    }

    @Override
    public boolean sentMessageByMessageType(SentMessageForm sentMessageForm){
        return false;
    }

    @Override
    public void logoutWebsocketByToken(String token, String userId) {

    }
}


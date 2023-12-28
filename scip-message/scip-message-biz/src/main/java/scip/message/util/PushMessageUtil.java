package scip.message.util;

import com.alibaba.fastjson.JSONObject;
import scip.base.OnlineUserModel;
import scip.base.OnlineUserProvider;
import scip.base.UserInfo;
import scip.message.entity.MessageEntity;
import scip.util.JsonUtil;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 消息推送工具类
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class PushMessageUtil {

    /**
     * 工作流消息发送
     *
     * @param toUserIds
     * @param entity
     * @param userInfo
     */
    public static void pushMessage(List<String> toUserIds, MessageEntity entity, UserInfo userInfo,int messageType){
        for (int i = 0; i < toUserIds.size(); i++) {
            for (OnlineUserModel item : OnlineUserProvider.getOnlineUserList()) {
                if (toUserIds.get(i).equals(item.getUserId()) && userInfo.getTenantId().equals(item.getTenantId())) {
                    JSONObject map = new JSONObject();
                    map.put("method", "messagePush");
                    map.put("unreadNoticeCount", 1);
                    map.put("messageType", messageType);
                    map.put("userId", userInfo.getTenantId());
                    map.put("toUserId", toUserIds);
                    map.put("title", entity.getTitle());
                    map.put("id",entity.getId());
                    map.put("messageDefaultTime", entity.getLastModifyTime() != null ? entity.getLastModifyTime().getTime() : null);
                    OnlineUserProvider.sendMessage(item, map);
                }
            }
        }
    }

}

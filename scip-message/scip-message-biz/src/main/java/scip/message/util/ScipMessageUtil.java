package scip.message.util;

import scip.message.entity.MessageEntity;
import scip.message.entity.MessageReceiveEntity;
import scip.util.RandomUtil;

import java.util.Date;

/**
 * 消息实体类
 *
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip
 * @日期： 2021/4/22 9:06
 */
public class ScipMessageUtil {
    public static MessageEntity setMessageEntity(String userId, String tenantId, String title,String bodyText,Integer recType) {
        MessageEntity entity = new MessageEntity();
        entity.setTitle(title);
        entity.setBodyText(bodyText);
        entity.setId(RandomUtil.uuId());
        entity.setType(recType);
        entity.setCreatorUser(userId);
        entity.setCreatorTime(new Date());
        entity.setLastModifyTime(entity.getCreatorTime());
        entity.setLastModifyUserId(entity.getCreatorUser());
        entity.setTenantId(tenantId);
        return entity;
    }

    public static MessageReceiveEntity setMessageReceiveEntity(String messageId, String toUserId, String tenantId){
        MessageReceiveEntity entity = new MessageReceiveEntity();
        entity.setId(RandomUtil.uuId());
        entity.setMessageId(messageId);
        entity.setUserId(toUserId);
        entity.setIsRead(0);
        entity.setTenantId(tenantId);
        return entity;
    }
}

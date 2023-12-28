package scip.message.model.websocket;

import scip.base.UserInfo;
import scip.message.entity.MessageEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 发送消息到mq模型
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SendMessageModel implements Serializable {

    private List<String> toUserIds;

    private MessageEntity entity;

    private UserInfo userInfo;

    private Integer messageType;

}

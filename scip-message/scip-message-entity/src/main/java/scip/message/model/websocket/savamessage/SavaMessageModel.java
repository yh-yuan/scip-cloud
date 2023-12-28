package scip.message.model.websocket.savamessage;

import com.alibaba.fastjson.annotation.JSONField;
import scip.message.model.websocket.model.MessageModel;
import lombok.Data;

import java.io.Serializable;

/**
 * 保存消息模型
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class SavaMessageModel extends MessageModel implements Serializable {

    @JSONField(name = "UserId")
    private String userId;

    private String toUserId;

    private Long dateTime;

    private String headIcon;

    private Long latestDate;

    private String realName;

    private String account;

    private String toAccount;

    private String toRealName;

    private String toHeadIcon;

    private String messageType;

    private Object toMessage;

}

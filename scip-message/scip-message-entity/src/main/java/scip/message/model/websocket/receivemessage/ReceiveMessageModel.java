package scip.message.model.websocket.receivemessage;

import com.fasterxml.jackson.annotation.JsonIgnore;
import scip.message.model.websocket.model.MessageModel;
import lombok.Data;

import java.io.Serializable;

/**
 * 接受消息模型
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class ReceiveMessageModel extends MessageModel implements Serializable {

    private String formUserId;

    private Long dateTime;

    private String headIcon;

    private Long latestDate;

    private String realName;

    private String account;

    private String messageType;

    private Object formMessage;

    @JsonIgnore
    private String userId;

}

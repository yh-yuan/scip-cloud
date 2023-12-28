package scip.message.model.websocket.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 消息模型
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class MessageModel implements Serializable {

    protected String method;

}

package scip.message.model.websocket.onconnettion;

import scip.message.model.websocket.model.MessageModel;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户在线推送模型
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class OnLineModel extends MessageModel implements Serializable {

    /**
     * 在线用户
     */
    private String userId;

    public OnLineModel(String method, String userId) {
        super.method = method;
        this.userId = userId;
    }
}

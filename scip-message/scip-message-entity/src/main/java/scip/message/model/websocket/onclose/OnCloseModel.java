package scip.message.model.websocket.onclose;

import scip.message.model.websocket.model.MessageModel;
import lombok.Data;

import java.io.Serializable;

/**
 * 关闭连接model
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class OnCloseModel extends MessageModel implements Serializable {

    private String userId;

    public OnCloseModel(String userId, String method) {
        this.userId = userId;
        super.method = method;
    }
}

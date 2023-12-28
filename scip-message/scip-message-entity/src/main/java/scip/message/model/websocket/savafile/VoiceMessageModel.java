package scip.message.model.websocket.savafile;

import lombok.Data;

import java.io.Serializable;

/**
 * 语音消息模型
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class VoiceMessageModel extends MessageTypeModel implements Serializable {

    private String length;

    public VoiceMessageModel(String length, String path) {
        this.length = length;
        super.path = path;
    }

}

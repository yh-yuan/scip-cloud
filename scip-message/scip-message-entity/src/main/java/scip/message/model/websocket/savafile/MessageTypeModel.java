package scip.message.model.websocket.savafile;

import lombok.Data;

import java.io.Serializable;

/**
 * 图片和语音共有属性
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class MessageTypeModel implements Serializable {

    protected String path;

}

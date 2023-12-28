package scip.message.model.websocket.onconnettion;

import scip.message.model.websocket.model.MessageModel;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 刚连接websocket时推送的模型
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class OnConnectionModel extends MessageModel implements Serializable {

    private List<String> onlineUsers;

    private List unreadNums;

    private Integer unreadNoticeCount;

    private String noticeDefaultText;

    private Integer unreadMessageCount;

    private String messageDefaultText;

    private String userId;

}

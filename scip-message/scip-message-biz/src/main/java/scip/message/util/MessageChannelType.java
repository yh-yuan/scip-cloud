package scip.message.util;

/**
 * 接收消息通道类型
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public class MessageChannelType {

    /**
     * 工作流
     */
    public static final String CHANNEL_WORKFLOW = "workFlow";

    /**
     * 连接上时推送未读消息
     */
    public static final String CHANNEL_INITMESSAGE = "initMessage";

    /**
     * 发送消息
     */
    public static final String CHANNEL_SENDMESSAGE = "sendMessage";

    /**
     * 在线推送提醒
     */
    public static final String CHANNEL_ONLINE = "Online";

    /**
     * 接受消息
     */
    public static final String CHANNEL_RECEIVEMESSAGE = "receiveMessage";

    /**
     * 关闭连接
     */
    public static final String CHANNEL_OFFLINE = "Offline";

}

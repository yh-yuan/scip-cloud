package scip.message.util;

/**
 * 获取消息参数
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
public enum MessageParameterEnum {

    /**
     * 接收者ID
     */
    PARAMETER_TOUSERID("toUserId"),
    PARAMETER_MESSAGETYPE("messageType"),
    PARAMETER_MESSAGECONTENT("messageContent"),
    PARAMETER_TOKEN("token"),
    PARAMETER_METHOD("method"),
    PARAMETER_MOBILEDEVICE("mobileDevice"),
    ;

    private String value;

    MessageParameterEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}

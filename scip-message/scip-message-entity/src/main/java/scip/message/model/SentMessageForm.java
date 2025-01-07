package scip.message.model;

import scip.base.UserInfo;
import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 消息模型
 *
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2021/4/20 11:44
 */
@Data
public class SentMessageForm {
    /**
     * 接收人员用户ID组
     */
    private List<String> toUserIds;

    /**
     * 消息模板Id
     */
    private String templateId;

    /**
     * 内容
     */
    private String content;

    /**
     * 参数
     */
    private Map<String, Object> parameterMap;

    /**
     * 是否发送站内信
     */
    private boolean sysMessage;

    /**
     * 站内信
     */
    private String title;

    /**
     * 站内信
     */
    private Map<String,String> contentMsg;

    /**
     * 用户信息
     */
    private UserInfo userInfo;

    /**
     * 业务表id
     */
    private String bussinessId;

    /**
     * 业务类型（流程编码）
     */
    private String enCode;

}

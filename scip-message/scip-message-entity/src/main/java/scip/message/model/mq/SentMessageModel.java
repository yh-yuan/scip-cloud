package scip.message.model.mq;

import scip.base.UserInfo;
import scip.message.entity.MessageEntity;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 发送公告到消息队列中的模型
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class SentMessageModel implements Serializable {

    /**
     * 接收者的id
     */
    private List<String> idList;

    /**
     * 消息实体
     */
    private MessageEntity entity;

    /**
     * 用户模型
     */
    private UserInfo userInfo;

    /**
     * 当前是否为发送公告的最后一次
     */
    private Boolean countEnd;

    /**
     * redis中的键
     */
    private String cacheKey;

    public SentMessageModel() {
    }

    public SentMessageModel(List<String> idList, MessageEntity entity, UserInfo userInfo, Boolean countEnd, String cacheKey) {
        this.idList = idList;
        this.entity = entity;
        this.userInfo = userInfo;
        this.countEnd = countEnd;
        this.cacheKey = cacheKey;
    }
}

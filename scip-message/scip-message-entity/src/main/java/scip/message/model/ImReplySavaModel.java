package scip.message.model;

import lombok.Data;

import java.util.Date;

/**
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class ImReplySavaModel {

    private String userId;

    private String receiveUserId;

    private Date receiveTime;

    public ImReplySavaModel(String userId, String receiveUserId, Date receiveTime) {
        this.userId = userId;
        this.receiveUserId = receiveUserId;
        this.receiveTime = receiveTime;
    }
}

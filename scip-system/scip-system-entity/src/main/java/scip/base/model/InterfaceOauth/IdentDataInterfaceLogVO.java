package scip.base.model.InterfaceOauth;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 数据接口调用日志
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class IdentDataInterfaceLogVO implements Serializable {

    private String id;

    private String invokId;

    private Date invokTime;

    private String userId;

    private String invokIp;

    private String invokDevice;

    private String invokType;

    private Integer invokWasteTime;

    private String tenantId;

    private String oauthAppId;

    private String fullName;

    private String enCode;

}

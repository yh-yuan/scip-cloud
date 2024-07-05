package scip.model;
import lombok.Data;

import java.io.Serializable;

@Data
public class JwtVO  implements Serializable {

    /**
     * 用户主键
     */
    private String userId;

    /**
     * 用户姓名
     */
    private String userName;

    /**
     * 租户id
     */
    private String tenantId;

    /**
     * 租户名称
     */
    private String tenantName;

    private String token;
}

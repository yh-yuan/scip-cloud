package scip.permission.model.user;

import scip.base.user.UserTenantModel;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户信息模型
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class UserInfoModel extends UserTenantModel implements Serializable {
    private String userId;

    public UserInfoModel() {
    }

    public UserInfoModel(String userId, String tenantId, String dbName, boolean isAssignDataSource) {
        super(tenantId, dbName, isAssignDataSource);
        this.userId = userId;
    }
}

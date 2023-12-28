package scip.permission.model.role;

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
public class RoleInfoModel extends UserTenantModel implements Serializable {
    private String id;

    public RoleInfoModel() {
    }

    public RoleInfoModel(String id, String tenantId, String dbName, boolean isAssignDataSource) {
        super(tenantId, dbName, isAssignDataSource);
        this.id = id;
    }
}

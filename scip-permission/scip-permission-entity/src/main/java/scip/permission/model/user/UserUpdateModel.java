package scip.permission.model.user;

import scip.base.user.UserTenantModel;
import scip.permission.entity.UserEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * 修改用户模型
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class UserUpdateModel extends UserTenantModel implements Serializable {
    private UserEntity entity;

    public UserUpdateModel(UserEntity entity, String tenantId, String dbName, boolean isAssignDataSource) {
        super(tenantId, dbName, isAssignDataSource);
        this.entity = entity;
    }

    public UserUpdateModel() {
    }
}

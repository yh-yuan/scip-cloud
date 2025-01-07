package scip.permission.fallback;

import scip.permission.UserRelationApi;
import scip.permission.entity.UserRelationEntity;
import scip.permission.model.authorize.AuthorizeListModel;
import scip.permission.model.permission.PermissionModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 获取用户关系Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class UserRelationApiFallback implements UserRelationApi {
    @Override
    public List<UserRelationEntity> getList(String userId) {
        return new ArrayList<>();
    }

    @Override
    public List<UserRelationEntity> getList(String userId, String objectType) {
        return new ArrayList<>();
    }

    @Override
    public List<UserRelationEntity> getListByUserIdAll(List<String> id) {
        return new ArrayList<>();
    }

    @Override
    public List<UserRelationEntity> getListByObjectIdAll(List<String> id) {
        return new ArrayList<>();
    }

    @Override
    public List<PermissionModel> getObjectVoList(String objectType) {
        return new ArrayList<>();
    }

    @Override
    public List<UserRelationEntity> getListByObjectTypeId(String objectId, String objectType) {
        return new ArrayList<>();
    }

    @Override
    public List<UserRelationEntity> getUserListByTenantId(String userId, String tenantId) {
        return new ArrayList<>();
    }

    @Override
    public List<UserRelationEntity> getObjectListByTenantId(String objectId, String objectType, String tenantId) {
        return new ArrayList<>();
    }


}

package scip.permission.fallback;

import scip.permission.OrganizeAdminTratorApi;
import scip.permission.entity.OrganizeAdministratorEntity;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 获取组织信息Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class OrganizeAdminTratorApiFallback implements OrganizeAdminTratorApi {

    @Override
    public OrganizeAdministratorEntity getUserId(String userId, String organizeId) {
        return null;
    }

    @Override
    public List<OrganizeAdministratorEntity> getOrganizeAdminIsTratorEntity(String userId) {
        return null;
    }

    @Override
    public List<OrganizeAdministratorEntity> getListByUserID(String userID) {
        return null;
    }
}

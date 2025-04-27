package scip.permission.fallback;

import scip.permission.OrganizeRelationApi;
import scip.permission.entity.OrganizeRelationEntity;
import scip.permission.model.organizerelation.AutoGetMajorOrgIdModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Component
public class OrganizeRelationFallback implements OrganizeRelationApi {
    @Override
    public List<OrganizeRelationEntity> getOrganizeRelationListByRoleIdsInAndOrganizeId(Collection<String> roleIds, String orgId) {
        return null;
    }

    @Override
    public Boolean existByRoleIdAndOrgId(String roleId, String orgId) {
        return false;
    }

    @Override
    public Boolean checkBasePermission(String userId, String orgId) {
        return false;
    }

    @Override
    public String autoGetMajorOrganizeId(AutoGetMajorOrgIdModel autoGetMajorOrgIdModel) {
        return "";
    }

    @Override
    public String autoGetMajorPositionId(String userId, String organizeId, String positionId) {
        return "";
    }

    @Override
    public List<OrganizeRelationEntity> getRelationListByOrganizeId(List<String> ableIds, String type) {
        return new ArrayList();
    }
}

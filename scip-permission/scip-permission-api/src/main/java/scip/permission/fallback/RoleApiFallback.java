package scip.permission.fallback;

import org.springframework.stereotype.Component;
import scip.base.vo.ListVO;
import scip.permission.RoleApi;
import scip.permission.entity.RoleEntity;
import scip.permission.model.role.RoleInfoModel;
import scip.permission.model.role.RoleModel;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Component
public class RoleApiFallback implements RoleApi {
    @Override
    public List<RoleEntity> getListByUserId(RoleInfoModel roleInfoModel) {
        return new ArrayList<RoleEntity>(16);
    }

    @Override
    public RoleEntity getInfoById(String id) {
        return null;
    }

    @Override
    public List<String> getRoleIdsByCurrentUser() {
        return new ArrayList<>();
    }

    @Override
    public List<RoleEntity> getListByIds(List<String> roleIds) {
        return new ArrayList<>();
    }

    @Override
    public List<String> getAllRoleIdsByUserIdAndOrgId(String userId, String orgId) {
        return new ArrayList<>();
    }

    @Override
    public List<RoleEntity> getListAll() {
        return new ArrayList<>();
    }

    @Override
    public Map<String, Object> getRoleMap(String type) {
        return new HashMap<>();
    }

    @Override
    public ListVO<RoleModel> getListByOrganizeIds(String tenantId, @Valid Map<String, List<String>> organizeIds) {
        return new ListVO<>();
    }
}

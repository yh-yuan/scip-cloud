package scip.permission.fallback;

import org.springframework.stereotype.Component;
import scip.base.vo.ListVO;
import scip.permission.OrganizeApi;
import scip.permission.entity.OrganizeEntity;
import scip.permission.model.organize.OrganizeDepartSelectorListVO;
import scip.permission.model.organize.OrganizeSelectorByAuthVO;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 获取组织信息Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class OrganizeApiFallback implements OrganizeApi {
    @Override
    public OrganizeEntity getInfoById(String organizeId) {
        return new OrganizeEntity();
    }

    @Override
    public List<OrganizeEntity> getList() {
        return new ArrayList<>(16);
    }

    @Override
    public List<OrganizeEntity> getOrganizeName(List<String> id) {
        return  new ArrayList<>(16);
    }

    @Override
    public OrganizeEntity getByFullName(String fullName) {
        return null;
    }

    @Override
    public List<OrganizeEntity> getOrganizeId(String organizeId) {
        return new ArrayList<>(16);
    }

    @Override
    public String getFullNameByOrgIdTree(String organizeIdTree) {
        return null;
    }

    @Override
    public Map<String, Object> getOrgMap(String type,String category) {
        return new HashMap<>();
    }

    @Override
    public String getOrganizeIdTree(OrganizeEntity organizeEntity) {
        return null;
    }

    @Override
    public void save(OrganizeEntity organizeEntity) {}

    @Override
    public List<OrganizeEntity> getOrganizeByParentId(){
        return new ArrayList<OrganizeEntity>();
    }

    @Override
    public void updateOrganizeEntity(String organizeId, OrganizeEntity organizeEntity){}

    @Override
    public List<String> getUnderOrganizations(String organizeId) {
        return null;
    }

    @Override
    public List<String> upWardRecursion(String organizeId) {
        return new ArrayList();
    }

    @Override
    public ListVO<OrganizeSelectorByAuthVO> getDepartmentSelectorByAuth(String id, String tenantId) {
        return new ListVO<>();
    }

    @Override
    public ListVO<OrganizeDepartSelectorListVO> getListDepartmentForTenant(String id, String tenantId) {
        return new ListVO<>();
    }

    @Override
    public List<OrganizeEntity> getOrganizeDepartmentAll(String organize) {
        return new ArrayList<>();
    }
}

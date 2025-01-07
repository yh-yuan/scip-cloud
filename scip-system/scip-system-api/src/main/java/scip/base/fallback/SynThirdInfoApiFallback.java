package scip.base.fallback;

import scip.base.SynThirdInfoApi;
import scip.base.entity.SynThirdInfoEntity;
import scip.permission.model.SynOrganizeDeleteModel;
import scip.permission.model.SynOrganizeModel;
import scip.permission.model.SynThirdQyModel;
import scip.permission.model.SysThirdDeleteModel;
import org.springframework.stereotype.Component;

/**
 * 第三方工具同步表模型
 *
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip
 * @日期： 2021/4/25 9:21
 */
@Component
public class SynThirdInfoApiFallback implements SynThirdInfoApi {

    @Override
    public SynThirdInfoEntity getInfoBySysObjId(String thirdType, String dataType, String id, String tenantId, String dbName, boolean isAssign) {
        return null;
    }
    @Override
    public SynThirdInfoEntity getInfoByThirdObjIdByTenant(String thirdType, String dataType, String id, String tenantId) {
        return null;
    }



    @Override
    public void createUserSysToQy(SynThirdQyModel synThirdQyModel) {
    }

    @Override
    public void createUserSysToDing(SynThirdQyModel synThirdQyModel) {
    }

    @Override
    public void updateUserSysToQy(SynThirdQyModel synThirdQyModel) {

    }

    @Override
    public void updateUserSysToDing(SynThirdQyModel synThirdQyModel) {

    }

    @Override
    public void deleteUserSysToQy(SysThirdDeleteModel sysThirdDeleteModel) {

    }

    @Override
    public void deleteUserSysToDing(SysThirdDeleteModel sysThirdDeleteModel) {

    }

    @Override
    public void createDepartmentSysToQy(SynOrganizeModel synOrganizeModel) {

    }

    @Override
    public void createDepartmentSysToDing(SynOrganizeModel synOrganizeModel) {

    }

    @Override
    public void updateDepartmentSysToQy(SynOrganizeModel synOrganizeModel) {

    }

    @Override
    public void updateDepartmentSysToDing(SynOrganizeModel synOrganizeModel) {

    }

    @Override
    public void deleteDepartmentSysToQy(SynOrganizeDeleteModel synOrganizeDeleteModel) {

    }

    @Override
    public void deleteDepartmentSysToDing(SynOrganizeDeleteModel synOrganizeDeleteModel) {

    }
}

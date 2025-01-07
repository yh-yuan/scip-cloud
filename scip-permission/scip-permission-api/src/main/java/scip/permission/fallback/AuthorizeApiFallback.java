package scip.permission.fallback;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import scip.base.model.base.SystemBaeModel;
import scip.base.model.button.ButtonModel;
import scip.base.model.column.ColumnModel;
import scip.base.model.engineForm.EngineFormModel;
import scip.base.model.form.ModuleFormModel;
import scip.base.model.module.ModuleModel;
import scip.base.model.resource.ResourceModel;
import scip.permission.AuthorizeApi;
import scip.permission.entity.AuthorizeEntity;
import scip.permission.model.authorize.AuthorizeConditionModel;
import scip.permission.model.authorize.AuthorizeVO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 获取权限信息Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class AuthorizeApiFallback implements AuthorizeApi {

    @Override
    public List<AuthorizeEntity> getListByObjectId(String objectId) {
        return null;
    }

    @Override
    public List<AuthorizeEntity> getListByObjectId(String objectId, String type) {
        return new ArrayList<>();
    }

    @Override
    public List<AuthorizeEntity> getListByItem(String itemId, String itemType, String objectType) {
        return new ArrayList<>();
    }

    @Override
    public List<AuthorizeEntity> getListByTenantId(String itemId, String itemType, String objectType, String tenantId) {
        return new ArrayList<>();
    }

    /**
     * 根据对象类型获取列表
     *
     * @param objectType 对象主键
     * @param type
     * @return
     */
    @Override
    public List<AuthorizeEntity> getListByObjectType(String objectType, String type) {
        return new ArrayList<>();
    }

    @Override
    public void remove(QueryWrapper<AuthorizeEntity> queryWrapper) {

    }

    @Override
    public AuthorizeVO getAuthorize(boolean isCache) {
        List<ModuleModel> moduleList = new ArrayList<>();
        List<ButtonModel> buttonList = new ArrayList<>();
        List<ColumnModel> columnList = new ArrayList<>();
        List<ResourceModel> resourceList = new ArrayList<>();
        List<ModuleFormModel> formsList = new ArrayList<>();
        List<EngineFormModel> engineFormList = new ArrayList<>();
        List<SystemBaeModel> systemBaeModels = new ArrayList<>();
//        List<SystemBaeModel> systemBaeModels = new ArrayList<>();

        return new AuthorizeVO(moduleList, buttonList, columnList, resourceList, formsList, engineFormList, systemBaeModels,null);
    }

    /**
     * 获取权限集合
     *
     * @param isCache
     * @param appId
     * @param clientSecret
     * @return
     */
    @Override
    public AuthorizeVO getAuthorizeBySystem(boolean isCache, String appId, String clientSecret) throws Exception {
        return null;
    }

    @Override
    public byte[] getConditionSql(AuthorizeConditionModel conditionModel) {
        return null;
    }

    @Override
    public byte[] getCondition(AuthorizeConditionModel conditionModel) {
        return null;
    }

    @Override
    public List<SystemBaeModel> systemListByRoleIds(List<String> roleIds) {
        return new ArrayList<>();
    }

    @Override
    public List<SystemBaeModel> findSystem(List<String> roleIds) {
        return new ArrayList<>();
    }

    @Override
    public List<ModuleModel> findModule(String objectId) {
        return null;
    }

    @Override
    public List<ButtonModel> findButton(String objectId) {
        return null;
    }

    @Override
    public List<ColumnModel> findColumn(String objectId) {
        return null;
    }

    @Override
    public List<ResourceModel> findResource(String objectId) {
        return null;
    }

    @Override
    public List<ModuleFormModel> findForms(String objectId) {
        return null;
    }

    @Override
    public List<EngineFormModel> findEngineForm(String objectId) {
        return null;
    }

    @Override
    public List<SystemBaeModel> findSystem(String objectId) {
        return null;
    }

    @Override
    public List<ModuleModel> findModuleAdmin(Integer mark) {
        return null;
    }

    @Override
    public List<ButtonModel> findButtonAdmin(Integer mark) {
        return null;
    }

    @Override
    public List<ColumnModel> findColumnAdmin(Integer mark) {
        return null;
    }

    @Override
    public List<ResourceModel> findResourceAdmin(Integer mark) {
        return null;
    }

    @Override
    public List<ModuleFormModel> findFormsAdmin(Integer mark) {
        return null;
    }

    @Override
    public List<EngineFormModel> findEngineFormAdmin(Integer mark) {
        return null;
    }
}

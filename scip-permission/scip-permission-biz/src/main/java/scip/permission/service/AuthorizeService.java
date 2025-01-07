package scip.permission.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.UserInfo;
import scip.base.model.advancedquery.OnlineDynamicSqlModel;
import scip.base.model.base.SystemBaeModel;
import scip.base.model.button.ButtonModel;
import scip.base.model.column.ColumnModel;
import scip.base.model.engineForm.EngineFormModel;
import scip.base.model.form.ModuleFormModel;
import scip.base.model.module.ModuleModel;
import scip.base.model.resource.ResourceModel;
import scip.permission.entity.AuthorizeEntity;
import scip.permission.model.authorize.*;
import org.mybatis.dynamic.sql.select.QueryExpressionDSL;
import org.mybatis.dynamic.sql.select.SelectModel;

import java.util.List;

/**
 * 操作权限
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface AuthorizeService extends IService<AuthorizeEntity> {

    /**
     * 获取权限（菜单、按钮、列表）
     *
     * @param userInfo 对象
     * @return
     */
    AuthorizeVO getAuthorize(UserInfo userInfo,String appId,String clientSecret)throws Exception;

    /**
     * 获取权限（菜单、按钮、列表）
     *
     * @param isCache 是否存在redis
     * @param appId
     * @param clientSecret
     * @return
     */
    AuthorizeVO getAuthorize(boolean isCache,String appId,String clientSecret) throws Exception;

    /**
     * 创建
     *
     * @param objectId      对象主键
     * @param authorizeList 实体对象
     */
    void save(String objectId, AuthorizeDataUpForm authorizeList);

    /**
     * 创建
     *
     * @param saveBatchForm 对象主键
     */
    void saveBatch(SaveBatchForm saveBatchForm, boolean isBatch);

    /**
     * 根据用户id获取列表
     *
     * @param isAdmin 是否管理员
     * @param userId  用户主键
     * @return
     */
    List<AuthorizeEntity> getListByUserId(boolean isAdmin, String userId);

    /**
     * 根据对象Id获取列表
     *
     * @param objectId 对象主键
     * @return
     */
    List<AuthorizeEntity> getListByObjectId(String objectId);

    Boolean existByObjId(String objectId);

    Boolean existByObjId(String objectId,String tenantId);

    /**
     * 根据对象Id获取列表
     *
     * @param objectId 对象主键
     * @param itemType 对象主键
     * @return
     */
    List<AuthorizeEntity> getListByObjectId(String objectId, String itemType);

    /**
     * 根据对象Id获取列表
     *
     * @param objectType 对象主键
     * @return
     */
    List<AuthorizeEntity> getListByObjectAndItem(String itemId, String objectType);

    List<AuthorizeEntity> getListByItemId(String itemId);

    List<AuthorizeEntity> getListByItem(String itemId, String itemType, String objectType);

    List<AuthorizeEntity> getListByTenantId(String itemId, String itemType, String objectType, String tenantId);

    void saveAuth(String itemId, SaveAuthForm saveAuthForm);

    byte[] getCondition(AuthorizeConditionModel conditionModel) throws Exception;

    byte[] getConditionSql(String moduleId, String tableName, QueryExpressionDSL<SelectModel>.QueryExpressionWhereBuilder from, List<OnlineDynamicSqlModel> sqlModelList) throws Exception;

    /**
     * 通过角色id集合获取系统
     *
     * @param roleIds
     * @return
     */
    List<SystemBaeModel> systemListByRoleIds(List<String> roleIds);


    List<ModuleModel> findModule(String objectId);

    List<ButtonModel> findButton(String objectId);

    List<ColumnModel> findColumn(String objectId);

    List<ResourceModel> findResource(String objectId);

    List<ModuleFormModel> findForms(String objectId);

    List<EngineFormModel> findEngineForm(String objectId);

    List<SystemBaeModel> findSystem(String objectId);

    List<ModuleModel> findModuleAdmin(Integer mark);

    List<ButtonModel> findButtonAdmin(Integer mark);

    List<ColumnModel> findColumnAdmin(Integer mark);

    List<ResourceModel> findResourceAdmin(Integer mark);

    List<ModuleFormModel> findFormsAdmin(Integer mark);

    List<EngineFormModel> findEngineFormAdmin(Integer mark);

    List<ButtonModel> findButtonAdminByTenant(String mark, String tenantId);

    List<ColumnModel> findColumnAdminByTenant(String mark, String tenantId);

    List<ResourceModel> findResourceAdminByTenant(String mark, String tenantId);

    List<ModuleFormModel> findFormsAdminByTenant(String mark, String tenantId);

    void removeByItemIdAndObjectIdInAndObjectType(String itemId, String[] objectIds, String objectType);

    List<AuthorizeEntity> getListByObjectType(String objectType, String type);
}

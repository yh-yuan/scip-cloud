package scip.permission;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import scip.base.UserInfo;
import scip.base.model.base.SystemBaeModel;
import scip.base.model.button.ButtonModel;
import scip.base.model.column.ColumnModel;
import scip.base.model.engineForm.EngineFormModel;
import scip.base.model.form.ModuleFormModel;
import scip.base.model.module.ModuleModel;
import scip.base.model.resource.ResourceModel;
import scip.permission.fallback.AuthorizeApiFallback;
import scip.permission.entity.AuthorizeEntity;
import scip.permission.model.authorize.AuthorizeConditionModel;
import scip.permission.model.authorize.AuthorizeVO;
import scip.utils.FeignName;
import org.apache.ibatis.annotations.Param;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 获取权限信息Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.PERMISSION_SERVER_NAME, fallback = AuthorizeApiFallback.class, path = "/Authority")
public interface AuthorizeApi {

    /**
     * 根据对象Id获取列表
     *
     * @param objectId 对象主键
     * @return
     */
    @GetMapping("/GetListByObjectId/{objectId}")
    List<AuthorizeEntity> getListByObjectId(@PathVariable("objectId") String objectId);

    /**
     * 根据对象Id获取列表
     *
     * @param objectId 对象主键
     * @return
     */
    @GetMapping("/GetListByObjectId/{objectId}/{type}")
    List<AuthorizeEntity> getListByObjectId(@PathVariable("objectId") String objectId,@PathVariable("type") String type);

    /**
     * 根据项目Id获取列表
     *
     * @param itemId 项目主键 itemType 项目类型 ObjectType 对象类型
     * @return
     */
    @GetMapping("/getListByItem")
    List<AuthorizeEntity> getListByItem(@RequestParam("itemId") String itemId, @RequestParam("itemType") String itemType,
                                        @RequestParam("objectType") String objectType);

    /**
     * 根据项目Id获取列表
     *
     * @param itemId 项目主键 itemType 项目类型 ObjectType 对象类型 tenantId 租户ID
     * @return
     */
    @GetMapping("/getListByTenantId")
    List<AuthorizeEntity> getListByTenantId(@RequestParam("itemId") String itemId, @RequestParam("itemType") String itemType,
                                        @RequestParam("objectType") String objectType, @RequestParam("tenantId") String tenantId);

    /**
     * 根据对象类型获取列表
     *
     * @param objectType 对象主键
     * @return
     */
    @GetMapping("/getListByObjectType/{objectType}/{type}")
    List<AuthorizeEntity> getListByObjectType(@PathVariable("objectType") String objectType,@PathVariable("type") String type);

    /**
     * 将查出来的某个对象删除
     * @param queryWrapper
     * @return
     */
    @GetMapping("/remove")
    void remove(QueryWrapper<AuthorizeEntity> queryWrapper);

    /**
     * 获取权限集合
     *
     * @param isCache
     * @return
     */
    @GetMapping("/getAuthorize")
    AuthorizeVO getAuthorize(@RequestParam("isCache") boolean isCache) throws Exception;

    /**
     * 获取权限集合
     *
     * @param isCache
     * @return
     */
    @GetMapping("/getAuthorizeBySystem")
    AuthorizeVO getAuthorizeBySystem(@RequestParam("isCache") boolean isCache,@RequestParam("appId") String appId,@RequestParam("clientSecret") String clientSecret) throws Exception;


    @PostMapping("/getConditionSql")
    byte[] getConditionSql(@RequestBody AuthorizeConditionModel conditionModel);

    @PostMapping("/getCondition")
    byte[] getCondition(@RequestBody AuthorizeConditionModel conditionModel) throws Exception;

    /**
     * 通过角色获取系统模型
     *
     * @param roleIds
     * @return
     */
    @PostMapping("/systemListByRoleIds")
    List<SystemBaeModel> systemListByRoleIds(@RequestBody List<String> roleIds);

    /**
     * 通过角色集合查询系统信息
     *
     * @param roleIds
     * @return
     */
    @PostMapping("/findSystem")
    List<SystemBaeModel> findSystem(@RequestBody List<String> roleIds);


    @GetMapping("/findModule")
    List<ModuleModel> findModule(@RequestParam("objectId") String objectId);
    @GetMapping("/findButton")
    List<ButtonModel> findButton(@RequestParam("objectId") String objectId);
    @GetMapping("/findColumn")
    List<ColumnModel> findColumn(@RequestParam("objectId") String objectId);
    @GetMapping("/findResource")
    List<ResourceModel> findResource(@RequestParam("objectId") String objectId);
    @GetMapping("/findForms")
    List<ModuleFormModel> findForms(@RequestParam("objectId") String objectId);
    @GetMapping("/findEngineForm")
    List<EngineFormModel> findEngineForm(@RequestParam("objectId") String objectId);
    @GetMapping("/findSystem")
    List<SystemBaeModel> findSystem(@RequestParam("objectId") String objectId);
    @GetMapping("/findModuleAdmin")
    List<ModuleModel> findModuleAdmin(@RequestParam("mark") Integer mark);
    @GetMapping("/findButtonAdmin")
    List<ButtonModel> findButtonAdmin(@RequestParam("mark") Integer mark);
    @GetMapping("/findColumnAdmin")
    List<ColumnModel> findColumnAdmin(@RequestParam("mark") Integer mark);
    @GetMapping("/findResourceAdmin")
    List<ResourceModel> findResourceAdmin(@RequestParam("mark") Integer mark);
    @GetMapping("/findFormsAdmin")
    List<ModuleFormModel> findFormsAdmin(@RequestParam("mark") Integer mark);
    @GetMapping("/findEngineFormAdmin")
    List<EngineFormModel> findEngineFormAdmin(@RequestParam("mark") Integer mark);
}

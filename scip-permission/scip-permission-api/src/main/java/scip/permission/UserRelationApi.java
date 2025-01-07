package scip.permission;

import scip.permission.entity.UserRelationEntity;
import scip.permission.fallback.UserRelationApiFallback;
import scip.permission.model.authorize.AuthorizeListModel;
import scip.permission.model.permission.PermissionModel;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 获取用户关系Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.PERMISSION_SERVER_NAME , fallback = UserRelationApiFallback.class, path = "/UserRelation")
public interface UserRelationApi {

    /**
     * 获取用户关系列表
     *
     * @return
     */
    @GetMapping("/getList/{userId}")
    List<UserRelationEntity> getList(@PathVariable("userId") String userId);

    /**
     * 获取用户关系列表
     *
     * @return
     */
    @GetMapping("/getList")
    List<UserRelationEntity> getList(@RequestParam("userId") String userId, @RequestParam("objectType") String objectType);

    /**
     * 获取用户关系列表
     *
     * @return
     */
    @PostMapping("/getListByUserIdAll")
    List<UserRelationEntity> getListByUserIdAll(@RequestBody List<String> id);

    /**
     * 获取用户关系列表
     *
     * @return
     */
    @PostMapping("/getListByObjectIdAll")
    List<UserRelationEntity> getListByObjectIdAll(@RequestBody List<String> id);

    /**
     * 获取个人信息页面用户组织/岗位/角色集合
     *
     */
    @GetMapping("/getObjectVoList/{objectType}")
    List<PermissionModel> getObjectVoList(@PathVariable("objectType")String objectType);

    /**
     * 获取用户关系列表
     *
     * @return
     */
    @GetMapping("/getListByObjectTypeId")
    List<UserRelationEntity> getListByObjectTypeId(@RequestParam("objectId") String objectId, @RequestParam("objectType") String objectType);

    @GetMapping("/getUserListByTenantId")
    List<UserRelationEntity> getUserListByTenantId(@RequestParam("userId") String userId, @RequestParam("tenantId") String tenantId);

    @GetMapping("/getObjectListByTenantId")
    List<UserRelationEntity> getObjectListByTenantId(@RequestParam("objectId") String objectId, @RequestParam("objectType") String objectType,
                                               @RequestParam("tenantId") String tenantId);

}

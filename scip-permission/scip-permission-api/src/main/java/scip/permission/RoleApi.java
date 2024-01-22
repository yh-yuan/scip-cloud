package scip.permission;

import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import scip.base.vo.ListVO;
import scip.permission.entity.RoleEntity;
import scip.permission.fallback.RoleApiFallback;
import scip.permission.model.role.RoleInfoModel;
import scip.permission.model.role.RoleModel;
import scip.utils.FeignName;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@FeignClient(name = FeignName.PERMISSION_SERVER_NAME, fallback = RoleApiFallback.class, path = "/Role")
public interface RoleApi {

    /**
     * 通过id获取角色信息(登录前)
     *
     * @param tenantId
     * @param dbName
     * @param id
     * @return
     */
    @PostMapping("/getListByUserId")
    List<RoleEntity> getListByUserId(@RequestBody RoleInfoModel roleInfoModel);

    /**
     * 通过id获取角色信息
     *
     * @param id
     * @return
     */
    @GetMapping("/getInfoById/{id}")
    RoleEntity getInfoById(@PathVariable("id") String id);

    /**
     * 当前用户拥有的所有角色集合
     *
     * @return
     */
    @GetMapping("/getRoleIdsByCurrentUser")
    List<String> getRoleIdsByCurrentUser();

    /**
     * 通过角色id集合获取角色信息
     *
     * @param roleIds
     * @return
     */
    @PostMapping("/getListByIds")
    List<RoleEntity> getListByIds(@RequestBody List<String> roleIds);

    @GetMapping("/getAllRoleIdsByUserIdAndOrgId")
    List<String> getAllRoleIdsByUserIdAndOrgId(@RequestParam("userId")String userId, @RequestParam("orgId")String orgId);

    @GetMapping("/getListAll")
    List<RoleEntity> getListAll();

    @GetMapping("/getRoleMap")
    Map<String, Object> getRoleMap(@RequestParam ("type")String type);

    /**
     * 通过组织id获取岗位列表
     *
     * @param organizeIds 组织id数组
     * @return 角色列表
     */
    @ApiOperation("获取角色列表通过组织id数组")
    @PostMapping("/getListByOrgIds/{tenantId}")
     ListVO<RoleModel> getListByOrganizeIds(@PathVariable("tenantId") String tenantId,@RequestBody @Valid Map<String,List<String>> organizeIds);
}

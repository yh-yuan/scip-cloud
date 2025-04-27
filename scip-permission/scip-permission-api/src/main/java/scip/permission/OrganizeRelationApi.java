package scip.permission;

import scip.permission.entity.OrganizeRelationEntity;
import scip.permission.fallback.OrganizeRelationFallback;
import scip.permission.model.organizerelation.AutoGetMajorOrgIdModel;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * 组织关系
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@FeignClient(name = FeignName.PERMISSION_SERVER_NAME, fallback = OrganizeRelationFallback.class, path = "/OrganizeRelation")
public interface OrganizeRelationApi {

    @GetMapping("/getOrganizeRelationListByRoleIdsInAndOrganizeId")
    List<OrganizeRelationEntity> getOrganizeRelationListByRoleIdsInAndOrganizeId(@RequestParam("roleIds") Collection<String> roleIds, @RequestParam("orgIds") String orgId);

    @GetMapping("/existByRoleIdAndOrgId")
    Boolean existByRoleIdAndOrgId(@RequestParam("roleId") String roleId, @RequestParam("orgId") String orgId);

    /**
     * 判断是否有可用权限
     *
     * @param userId
     * @param orgId
     * @return
     */
    @GetMapping("/checkBasePermission")
    Boolean checkBasePermission(@RequestParam("userId") String userId, @RequestParam("orgId") String orgId);

    @PostMapping("/checkBasePermission")
    String autoGetMajorOrganizeId(@RequestBody AutoGetMajorOrgIdModel autoGetMajorOrgIdModel);

    /**
     * 自动获取岗位id
     * @param userId
     * @param organizeId
     * @param positionId
     * @return
     */
    @GetMapping("/autoGetMajorPositionId")
    String autoGetMajorPositionId(@RequestParam("userId")String userId, @RequestParam("organizeId") String organizeId, @RequestParam("positionId") String positionId);

    @PostMapping("/getRelationListByOrganizeId")
    List<OrganizeRelationEntity> getRelationListByOrganizeId(@RequestBody List<String> ableIds,@RequestParam("type") String type);
}

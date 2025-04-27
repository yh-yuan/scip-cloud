package scip.permission.controller;

import scip.permission.OrganizeRelationApi;
import scip.permission.entity.OrganizeRelationEntity;
import scip.permission.model.organizerelation.AutoGetMajorOrgIdModel;
import scip.permission.service.OrganizeRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * 组织关系控制器
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@RestController
@RequestMapping("/OrganizeRelation")
public class OrganizeRelationController implements OrganizeRelationApi {

    @Autowired
    private OrganizeRelationService organizeRelationService;

    @Override
    @GetMapping("/getOrganizeRelationListByRoleIdsInAndOrganizeId")
    public List<OrganizeRelationEntity> getOrganizeRelationListByRoleIdsInAndOrganizeId(Collection<String> roleIds, String orgId) {
        return organizeRelationService.getRelationListByOrganizeIdAndRoleIds(orgId, roleIds);
    }

    @Override
    @GetMapping("/existByRoleIdAndOrgId")
    public Boolean existByRoleIdAndOrgId(@RequestParam("roleId") String roleId, @RequestParam("orgId") String orgId) {
        return organizeRelationService.existByRoleIdAndOrgId(roleId, orgId);
    }

    @Override
    @GetMapping("/checkBasePermission")
    public Boolean checkBasePermission(@RequestParam("userId") String userId, @RequestParam("orgId") String orgId) {
        return organizeRelationService.checkBasePermission(userId, orgId);
    }

    @Override
    @PostMapping("/checkBasePermission")
    public String autoGetMajorOrganizeId(@RequestBody AutoGetMajorOrgIdModel autoGetMajorOrgIdModel) {
        return organizeRelationService.autoGetMajorOrganizeId(autoGetMajorOrgIdModel.getUserId(), autoGetMajorOrgIdModel.getOrgIds(), autoGetMajorOrgIdModel.getOrganizeId());
    }

    @Override
    @GetMapping("/autoGetMajorPositionId")
    public String autoGetMajorPositionId(@RequestParam("userId")String userId, @RequestParam("organizeId") String organizeId, @RequestParam("positionId") String positionId) {
        return organizeRelationService.autoGetMajorPositionId(userId, organizeId, positionId);
    }

    @Override
    @PostMapping("/getRelationListByOrganizeId")
    public List<OrganizeRelationEntity> getRelationListByOrganizeId(@RequestBody List<String> ableIds,@RequestParam("type") String type) {
        return organizeRelationService.getRelationListByOrganizeId( ableIds, type);
    }
}

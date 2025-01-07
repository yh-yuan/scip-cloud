package scip.permission;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import scip.base.vo.ListVO;
import scip.permission.entity.OrganizeEntity;
import scip.permission.fallback.OrganizeApiFallback;
import scip.permission.model.organize.OrganizeDepartListVO;
import scip.permission.model.organize.OrganizeDepartSelectorListVO;
import scip.permission.model.organize.OrganizeSelectorByAuthVO;
import scip.utils.FeignName;

import java.util.List;
import java.util.Map;

/**
 * 获取组织信息Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 */
@FeignClient(name = FeignName.PERMISSION_SERVER_NAME, fallback = OrganizeApiFallback.class, path = "/Organize")
public interface OrganizeApi {
    /**
     * 通过id获取组织信息
     *
     * @param organizeId
     * @return
     */
    @GetMapping("/getInfoById/{organizeId}")
    OrganizeEntity getInfoById(@PathVariable("organizeId") String organizeId);

    /**
     * 获取组织信息
     *
     * @return
     */
    @GetMapping("/getList")
    List<OrganizeEntity> getList();

    /**
     * 获取组织信息
     *
     * @return
     */
    @GetMapping("/getListForTenant")
    List<OrganizeEntity> getListForTenant(@RequestParam("tenantId") String tenantId);

    /**
     * 获取组织信息
     *
     * @return
     */
    @PostMapping("/getOrganizeName")
    List<OrganizeEntity> getOrganizeName(@RequestBody List<String> id);

    /**
     * 通过fullName获取组织信息
     *
     * @param fullName
     * @return
     */
    @GetMapping("/getByFullName/{fullName}")
    OrganizeEntity getByFullName(@PathVariable("fullName") String fullName);


    /**
     * 获取组织信息
     *
     * @return
     */
    @GetMapping("/getOrganizeId/{organizeId}")
    List<OrganizeEntity> getOrganizeId(@PathVariable("organizeId") String organizeId);


    /**
     * 通过组织id树获取名称
     *
     * @param organizeIdTree 组织id树
     * @return 组织对象集合
     */
    @GetMapping("/organizeIdTree")
    String getFullNameByOrgIdTree(@RequestParam("organizeIdTree") String organizeIdTree);

    @GetMapping("/getOrgMap")
    Map<String, Object> getOrgMap(@RequestParam("type") String type, @RequestParam(value = "category", required = false) String category);

    /**
     * 获取父级组织id
     *
     * @param organizeEntity
     * @return
     */
    @PostMapping("/getOrganizeIdTree")
    String getOrganizeIdTree(@RequestBody OrganizeEntity organizeEntity);

    @PostMapping("/save")
    void save(@RequestBody OrganizeEntity organizeEntity);

    @GetMapping("/getOrganizeByParentId")
    List<OrganizeEntity> getOrganizeByParentId();

    @PostMapping("/updateOrganizeEntity/{organizeId}")
    void updateOrganizeEntity(@PathVariable("organizeId") String organizeId, @RequestBody OrganizeEntity organizeEntity);

    /**
     * @param organize
     * @return {@link List}<{@link OrganizeEntity}>
     */
    @GetMapping("/getOrganizeDepartmentAll/{organize}")
    List<OrganizeEntity> getOrganizeDepartmentAll(@PathVariable("organize") String organize);

    /**
     * 获取所有当前用户的组织及子组织
     *
     * @param organizeId
     * @return
     */
    @GetMapping("/getUnderOrganizations/{organizeId}")
    List<String> getUnderOrganizations(@PathVariable("organizeId") String organizeId);

    /**
     * 获取当前用户或者指定组织下的所有当前用户的组织及子组织
     *
     * @param organizeId
     * @return {@link List}<{@link OrganizeEntity}>
     */
//    @GetMapping("/getUnderOrganizationInfos")
//    List<OrganizeEntity> getUnderOrganizationInfos(@RequestParam("organizeId") String organizeId);

    @GetMapping("/getUnderOrganizationInfos")
    List<OrganizeEntity> getUnderOrganizationInfos(@RequestParam("organizeId") String organizeId,@RequestParam(value = "organizationId",required = false)String organizationId);


    /**
     * 获取当前用户或者指定组织下的所有当前用户的组织及子组织
     *
     * @param organizeId
     * @return {@link List}<{@link OrganizeEntity}>
     */
    @GetMapping("/getUnderDeptment")
    List<OrganizeEntity> getUnderDeptment(@RequestParam("organizeId") String organizeId);

    /**
     * 获取当前用户或者指定组织下的所有的组织及子组织（树结构）
     *
     * @param organizeId
     * @return
     */
    @GetMapping("/getChildDepartment")
    List<OrganizeDepartListVO> getChildDepartment(@RequestParam("organizeId") String organizeId);


    @GetMapping("/upWardRecursion")
    List<String> upWardRecursion(@RequestParam("organizeId") String organizeId);

    @GetMapping("/getDepartmentSelectorByAuth/{id}")
    ListVO<OrganizeSelectorByAuthVO> getDepartmentSelectorByAuth(@PathVariable("id") String id, @RequestParam("tenantId") String tenantId);


    /**
     * 获取部门下拉框
     *
     * @param id
     * @param tenantId
     * @return
     */
    @GetMapping("/Department/Selector/{id}/{tenantId}")
    ListVO<OrganizeDepartSelectorListVO> getListDepartmentForTenant(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId);

    /**
     * 根据一组id获取第一个组织
     *
     * @param ids
     * @return
     */
    @GetMapping("/getParentOrgByIds")
    OrganizeEntity getParentOrgByIds(@RequestParam("ids") String ids);


}
package scip.permission;

import scip.permission.entity.ProjectOrganizeEntity;
import scip.permission.fallback.OrganizeApiFallback;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 获取组织信息Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.PERMISSION_SERVER_NAME, fallback = OrganizeApiFallback.class, path = "/ProjectOrganize")
public interface ProjectOrganizeApi {
    /**
     * 通过id获取组织信息
     *
     * @param organizeId
     * @return
     */
    @GetMapping("/getInfoById/{organizeId}")
    ProjectOrganizeEntity getInfoById(@PathVariable("organizeId") String organizeId);

    /**
     * 获取组织信息
     *
     * @return
     */
    @GetMapping("/getList")
    List<ProjectOrganizeEntity> getList();

    /**
     * 获取组织信息
     *
     * @return
     */
    @PostMapping("/getOrganizeName")
    List<ProjectOrganizeEntity> getOrganizeName(@RequestBody List<String> id);

    /**
     * 通过fullName获取组织信息
     *
     * @param fullName
     * @return
     */
    @GetMapping("/getByFullName/{fullName}")
    ProjectOrganizeEntity getByFullName(@PathVariable("fullName") String fullName);


    /**
     * 获取组织信息
     *
     * @return
     */
    @GetMapping("/getOrganizeId/{organizeId}")
    List<ProjectOrganizeEntity> getOrganizeId(@PathVariable("organizeId") String organizeId);


    /**
     * 通过组织id树获取名称
     *
     * @param organizeIdTree 组织id树
     * @return 组织对象集合
     */
    @GetMapping("/organizeIdTree")
    String getFullNameByOrgIdTree(@RequestParam("organizeIdTree") String organizeIdTree);

    @GetMapping("/getOrgMap")
    Map<String,Object> getOrgMap(@RequestParam("type") String type,@RequestParam(value = "category",required = false) String category);

    /**
     * 获取父级组织id
     *
     * @param organizeEntity
     * @return
     */
    @PostMapping("/getOrganizeIdTree")
    String getOrganizeIdTree(@RequestBody ProjectOrganizeEntity organizeEntity);

    @PostMapping("/save")
    void save(@RequestBody ProjectOrganizeEntity organizeEntity);

    @GetMapping("/getOrganizeByParentId")
    List<ProjectOrganizeEntity> getOrganizeByParentId();

    @PostMapping("/updateOrganizeEntity/{organizeId}")
    void updateOrganizeEntity(@PathVariable("organizeId") String organizeId,@RequestBody ProjectOrganizeEntity organizeEntity);

    @GetMapping("/getOrganizeDepartmentAll/{organize}")
    List<ProjectOrganizeEntity> getOrganizeDepartmentAll(@PathVariable("organize") String organize);

    /**
     * 获取所有当前用户的组织及子组织
     *
     * @param organizeId
     * @return
     */
    @GetMapping("/getUnderOrganizations/{organizeId}")
    List<String> getUnderOrganizations(@PathVariable("organizeId")String organizeId);

    @GetMapping("/upWardRecursion")
    List<String> upWardRecursion(@RequestParam("organizeId")String organizeId);

}

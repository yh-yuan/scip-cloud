package scip.permission;

import io.swagger.annotations.ApiOperation;
import org.jetbrains.annotations.NotNull;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import scip.base.ActionResult;
import scip.exception.DataException;
import scip.permission.entity.UserEntity;
import scip.permission.entity.WxUserEntity;
import scip.permission.fallback.UserApiFallback;
import scip.permission.model.user.*;
import scip.utils.FeignName;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 获取用户信息Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 */
@FeignClient(name = FeignName.PERMISSION_SERVER_NAME, fallback = UserApiFallback.class, path = "/Users")
public interface UserApi {

    /**
     * 根据id获取用户
     *
     * @param id 用户id
     * @return
     */
    @PostMapping("/getUserName")
    List<UserEntity> getUserName(@RequestBody List<String> id);


    /**
     * 根据id获取用户
     *
     * @param userModel
     * @return
     */
    @PostMapping("/getUserNamePagination")
    List<UserEntity> getUserNamePagination(@RequestBody UserModel userModel);

    /**
     * 获取用户信息
     *
     * @param id 主键值
     * @return
     */
    @GetMapping("/{id}")
    ActionResult<UserInfoVO> getInfo(@PathVariable("id") String id) throws DataException;

    /**
     * 获取用户id
     *
     * @return
     */
    @GetMapping("/getListId")
    List<String> getListId();

    /**
     * 信息(登录前)
     *
     * @param userInfoModel
     * @return
     */
    @PostMapping("/getInfoByAccount")
    UserEntity getInfoByAccount(@RequestBody UserInfoModel userInfoModel);

    /**
     * 信息(登录前)
     *
     * @param userInfoModel
     * @return
     */
    @PostMapping("/getInfoByUserId")
    UserEntity getInfoByUserId(@RequestBody UserInfoModel userInfoModel);

    /**
     * 信息(登录前)
     *
     * @param userId
     * @return
     */
    @GetMapping("/getUserInfoByUserId/{userId}")
    UserEntity getUserInfoByUserId(@PathVariable("userId") String userId);
    /**
     * 通过id修改(登录前)
     *
     * @param userUpdateModel
     */
    @PostMapping("/updateById")
    Boolean updateById(@RequestBody UserUpdateModel userUpdateModel);

    @PostMapping("/update/{id}")
    Boolean update(@PathVariable("id") String id, @RequestBody UserEntity entity) throws Exception;

    /**
     * 通过account获取用户信息
     *
     * @param account
     * @return
     */
    @GetMapping("/getInfoByAccount/{account}")
    UserEntity getInfoByAccount(@PathVariable("account") String account);


    /**
     * 通过Id获取用户信息
     *
     * @param id 主键值
     * @return
     */
    @GetMapping("/getInfoById/{id}")
    UserEntity getInfoById(@PathVariable("id") String id);

    /**
     * 通过Id获取用户信息
     *
     * @param id 主键值
     * @return
     */
    @GetMapping("/getInfoByTenantId")
    UserEntity getInfoByTenantId(@RequestParam("id") String id, @RequestParam("tenantId") String tenantId);

    /**
     * 通过Id获取主管信息
     *
     * @param id 主键值
     * @return
     */
    @GetMapping("/getListByManagerId/{id}")
    List<UserEntity> getListByManagerId(@PathVariable("id") String id);

    /**
     * 获取用户信息
     *
     * @return
     */
    @GetMapping("/getList")
    List<UserEntity> getList();

    /**
     * 获取超级管理员
     *
     * @return
     */
    @GetMapping("/getAdminList")
    List<UserEntity> getAdminList();

    /**
     * 修改超级管理员
     *
     * @param adminIds
     * @return
     */
    @PostMapping("/setAdminListByIds")
    Boolean setAdminListByIds(@RequestBody List<String> adminIds);


    /**
     * 通过fullName获取用户信息
     *
     * @param fullName
     * @return
     */
    @GetMapping("/getByRealName/{fullName}")
    UserEntity getByRealName(@PathVariable("fullName") String fullName);

    @PostMapping("/updateUserById")
    Boolean updateUserById(@RequestBody UserEntity userEntity);

    @GetMapping("/getUserMap")
    Map<String, Object> getUserMap(@RequestParam("type") String type);

    @GetMapping("/getUsersByRoleCode")
    List<UserEntity> getUsersByRoleCode(@RequestParam("roleCode") String roleCode);

    @GetMapping({"/getUsersByRoleCodeTenantId"})
    List<UserEntity> getUsersByRoleCodeTenantId(@RequestParam("roleCode") String roleCode, @RequestParam("tenantId") String tenantId);

    /**
     * 通过mobile获取用户信息
     *
     * @param mobile
     * @return
     */
    @GetMapping("/getInfoByMobile/{mobile}")
    UserEntity getInfoByMobile(@PathVariable("mobile") String mobile);

    @PostMapping("/create")
    Boolean create(@RequestBody UserEntity userEntity) throws Exception;

    @PostMapping("/createAndReturnId")
    String createAndReturnId(@RequestBody UserEntity userEntity) throws Exception;

    @PostMapping("/delete")
    void delete(@RequestBody UserEntity userEntity);


    @PostMapping("/getUserByRoleList/{organizeId}")
    List<UserByRoleVO> getUserByRoleList(@PathVariable("organizeId") String organizeId);

    @GetMapping("/getUserByOrg")
    List<UserIdListVo> getUserByOrg(@RequestParam("orgId") String orgId, @RequestParam("keyword") String keyword);

    @PostMapping("/getUserIdList")
    List<String> getUserIdList(@RequestBody List<String> userIds);

    @PostMapping("/autoLogin")
    UserEntity wxAutoLogin(@RequestParam(value = "fWxId") String fWxId);

    @PostMapping("/insertWxUserId")
    Boolean insertWxUserId(@RequestBody WxUserEntity wxUserEntity);

    @GetMapping("/deleteWxUserId")
    Boolean deleteWxUserId(@RequestBody WxUserEntity wxUserEntity);

    /**
     * 新增用户,添加租户id
     *
     * @param userCrForm
     * @return
     */
    @PostMapping("/User")
    ActionResult<String> createByTenantId(@RequestBody @Valid UserCrForm userCrForm) throws Exception;

    /**
     * 获取用户列表
     *
     * @return ignore
     */
    /*
    @ApiOperation("获取用户列表")
    @GetMapping("/User/{tenantId}")
    ActionResult<PageListVO<UserListVO>> getUserListForTenant(@PathVariable("tenantId")String tenantId, @RequestParam("pagination") PaginationUser pagination);
    */
    @ApiOperation("删除用户")
    @GetMapping("/User/Delete/{id}/{tenantId}")
    ActionResult<String> deleteForTenant(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId);

    @ApiOperation("修改用户")
    @PostMapping("/User/{id}/{tenantId}")
    ActionResult<String> updateForTenant(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId, @RequestBody @Valid UserUpForm userUpForm) throws Exception;

    @ApiOperation("用户详情")
    @GetMapping("/User/{id}/{tenantId}")
    ActionResult<UserInfoVO> getInfoDetailForTenant(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId) throws DataException;

    @GetMapping("/getUserByOrgAndRoleCode")
    public List<UserIdListVo> getUserByOrgAndRoleCode(@RequestParam("orgId") String orgId, @RequestParam("roleCode") String roleCode, @RequestParam("keyword") String keyword);

    @ApiOperation("根据角色codes获取用户ids")
    @PostMapping("/getUserIdsByRoleCodes")
    Map<String, List<String>> getUserListByRoleCodes(@RequestBody List<String> roleCodes);

    @ApiOperation("根据角色ids获取用户ids")
    @PostMapping("/getUserIdsByRoleIds")
    Map<String, List<String>> getUserIdsByRoleIds(@NotNull @RequestBody List<String> roleIds);


    @ApiOperation("获取某个单位或者部门下的人员信息")
    @GetMapping("/getUserListByOrgOrDept")
    List<UserInfoVO> getUserListByOrgOrDept(@RequestParam("orgId") String orgId, @RequestParam("deptId") String deptId) throws DataException;

    @PostMapping("/getUserListByIds")
    List<UserEntity> getUserListByIds(@RequestBody List<String> userIds);

}

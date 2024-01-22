package scip.permission;

import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import scip.base.ActionResult;
import scip.base.vo.PageListVO;
import scip.exception.DataException;
import scip.permission.entity.UserEntity;
import scip.permission.entity.WxUserEntity;
import scip.permission.fallback.UserApiFallback;
import scip.permission.model.user.PaginationUser;
import scip.permission.model.user.UserByRoleVO;
import scip.permission.model.user.UserCrForm;
import scip.permission.model.user.UserInfoModel;
import scip.permission.model.user.UserInfoVO;
import scip.permission.model.user.UserListVO;
import scip.permission.model.user.UserModel;
import scip.permission.model.user.UserUpForm;
import scip.permission.model.user.UserUpdateModel;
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
 *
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
     *
     * @param userInfoModel
     * @return
     */
    @PostMapping("/getInfoByAccount")
    UserEntity getInfoByAccount(@RequestBody UserInfoModel userInfoModel);

    /**
     * 信息(登录前)
     *
     *
     * @param userInfoModel@return
     */
    @PostMapping("/getInfoByUserId")
    UserEntity getInfoByUserId(@RequestBody UserInfoModel userInfoModel);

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

    @PostMapping("/delete")
    void delete(@RequestBody UserEntity userEntity);


    @PostMapping("/getUserByRoleList/{organizeId}")
    List<UserByRoleVO> getUserByRoleList(@PathVariable("organizeId") String organizeId);

    @PostMapping("/getUserIdList")
    List<String> getUserIdList(@RequestBody List<String> userIds);

    @PostMapping("/autoLogin")
    UserEntity wxAutoLogin(@RequestParam(value = "fWxId") String fWxId);

    @PostMapping("/insertWxUserId")
    Boolean insertWxUserId(@RequestBody WxUserEntity wxUserEntity);

    @GetMapping("/deleteWxUserId")
    Boolean deleteWxUserId(@RequestBody  WxUserEntity wxUserEntity);

    /**
     * 新增用户,添加租户id
     * @param userCrForm
     * @return
     */
    @PostMapping("/User")
    ActionResult<String> createByTenantId(@RequestBody @Valid UserCrForm userCrForm) throws Exception;


    /**
     * 获取用户列表
     *
     * @param pagination 分页参数
     * @return ignore
     */
    @ApiOperation("获取用户列表")
    @GetMapping("/User/{tenantId}")
     ActionResult<PageListVO<UserListVO>> getUserListForTenant(@PathVariable("tenantId")String tenantId, @RequestParam("pagination") PaginationUser pagination) ;


    @ApiOperation("删除用户")
    @DeleteMapping("/User/{id}/{tenantId}")
     ActionResult<String> deleteForTenant(@PathVariable("id") String id,@PathVariable("tenantId") String tenantId);

    @ApiOperation("修改用户")
    @PutMapping("/User/{id}/{tenantId}")
     ActionResult<String> updateForTenant(@PathVariable("id") String id,@PathVariable("tenantId") String tenantId, @RequestBody @Valid UserUpForm userUpForm) throws Exception;

    @ApiOperation("用户详情")
    @GetMapping("/User/{id}/{tenantId}")
     ActionResult<UserInfoVO> getInfoDetailForTenant(@PathVariable("id") String id,@PathVariable("tenantId")String tenantId) throws DataException ;


    }

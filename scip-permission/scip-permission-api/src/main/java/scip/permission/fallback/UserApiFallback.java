package scip.permission.fallback;

import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import scip.base.ActionResult;
import scip.exception.DataException;
import scip.message.model.SentMessageForm;
import scip.permission.UserApi;
import scip.permission.entity.UserEntity;
import scip.permission.entity.WxUserEntity;
import scip.permission.model.user.*;

import javax.validation.Valid;
import java.util.*;

/**
 * 获取用户信息Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 */
@Component
@Slf4j
public class UserApiFallback implements UserApi {

    @Override
    public List<UserEntity> getUserName(List<String> id) {
        return new ArrayList<>();
    }

    @Override
    public List<UserEntity> getUserNamePagination(UserModel userModel) {
        return new ArrayList<>();
    }

    @Override
    public ActionResult<UserInfoVO> getInfo(String id) throws DataException {
        return null;
    }

    @Override
    public List<String> getListId() {
        return new ArrayList<>();
    }

    @Override
    public UserEntity getInfoByAccount(UserInfoModel userInfoModel) {
        return null;
    }

    @Override
    public UserEntity getInfoByUserId(UserInfoModel userInfoModel) {
        return null;
    }

    @Override
    public Boolean updateById(UserUpdateModel userUpdateModel) {
        return false;
    }

    @Override
    public UserEntity getUserInfoByUserId(String userId) {
        return null;
    }

    @Override
    public Boolean update(String id, UserEntity entity) {
        return false;
    }

    @Override
    public UserEntity getInfoByAccount(String account) {
        return null;
    }

    @Override
    public UserEntity getInfoById(String id) {
        return null;
    }

    @Override
    public UserEntity getInfoByTenantId(String id, String tenantId) {
        return null;
    }

    @Override
    public List<UserEntity> getListByManagerId(String id) {
        return new ArrayList<>();
    }

    @Override
    public List<UserEntity> getList() {
        return new ArrayList<>();
    }

    @Override
    public List<UserEntity> getAdminList() {
        return new ArrayList<>();
    }

    @Override
    public Boolean setAdminListByIds(List<String> adminIds) {
        return false;
    }

    @Override
    public UserEntity getByRealName(String fullName) {
        return null;
    }

    @Override
    public Boolean updateUserById(UserEntity userEntity) {
        return false;
    }

    @Override
    public Map<String, Object> getUserMap(String type) {
        return new HashMap<>();
    }

    @Override
    public List<UserEntity> getUsersByRoleCode(String roleCode) {
        return new ArrayList<>();
    }

    @Override
    public List<UserEntity> getUsersByRoleCodeTenantId(String roleCode, String tenantId) {
        return new ArrayList<>();
    }

    @Override
    public UserEntity getInfoByMobile(String mobile) {
        return null;
    }

    @Override
    public Boolean create(UserEntity userEntity) {
        return false;
    }

    @Override
    public String createAndReturnId(@RequestBody UserEntity userEntity) {
        return null;
    }

    @Override
    public void delete(UserEntity userEntity) {

    }

    @Override
    public List<UserByRoleVO> getUserByRoleList(String organizeId) {
        return new ArrayList<>();
    }

    @Override
    public List<UserIdListVo> getUserByOrg(String orgId, String keyword) {
        return new ArrayList<>();
    }

    @Override
    public List<String> getUserIdList(List<String> userIds) {
        return new ArrayList<>();
    }


    @Override
    public UserEntity wxAutoLogin(String fWxId) {
        log.error("微信自动登入调用错误");
        return null;
    }

    @Override
    public Boolean insertWxUserId(WxUserEntity wxUserEntity) {
        log.error("调用错误");
        return false;
    }

    @Override
    public Boolean deleteWxUserId(WxUserEntity wxUserEntity) {
        log.error("删除错误");
        return false;
    }

    @Override
    public ActionResult<String> createByTenantId(@Valid UserCrForm userCrForm) {
        return null;
    }

    /*
    @Override
    public ActionResult<PageListVO<UserListVO>> getUserListForTenant(@PathVariable("tenantId") String tenantId, PaginationUser pagination) {
       String a="1";
        return null;
    }
    */

    @Override
    public ActionResult<String> deleteForTenant(String id, String tenantId) {
        return null;
    }

    @Override
    public ActionResult<String> updateForTenant(String id, String tenantId, @Valid UserUpForm userUpForm) throws Exception {
        return null;
    }

    @Override
    public ActionResult<UserInfoVO> getInfoDetailForTenant(String id, String tenantId) throws DataException {
        return null;
    }

    @Override
    public List<UserIdListVo> getUserByOrgAndRoleCode(String orgId, String roleCode, String keyword) {
        return new ArrayList<>();
    }

    @Override
    public Map<String, List<String>> getUserListByRoleCodes(List<String> roleCodes) {
        return null;
    }

    @Override
    public Map<String, List<String>> getUserIdsByRoleIds(@NotNull List<String> roleIds) {
        return null;
    }

    @Override
    public List<UserInfoVO> getUserListByOrgOrDept(String orgId, String deptId) {
        return new ArrayList<>();
    }

    @Override
    public List<UserEntity> getUserListByIds(List<String> userIds) {
        return null;
    }

}

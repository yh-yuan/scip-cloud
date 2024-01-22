package scip.permission.fallback;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;
import scip.base.ActionResult;
import scip.base.vo.PageListVO;
import scip.exception.DataException;
import scip.permission.UserApi;
import scip.permission.entity.UserEntity;
import scip.permission.entity.WxUserEntity;
import scip.permission.model.user.PaginationUser;
import scip.permission.model.user.UserByRoleVO;
import scip.permission.model.user.UserCrForm;
import scip.permission.model.user.UserInfoModel;
import scip.permission.model.user.UserInfoVO;
import scip.permission.model.user.UserListVO;
import scip.permission.model.user.UserModel;
import scip.permission.model.user.UserUpForm;
import scip.permission.model.user.UserUpdateModel;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 获取用户信息Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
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
    public ActionResult<UserInfoVO> getInfo(String id)  throws DataException {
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
    public Boolean update(String id, UserEntity entity) {return false; }

    @Override
    public UserEntity getInfoByAccount(String account) {
        return null;
    }

    @Override
    public UserEntity getInfoById(String id) {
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
    public UserEntity getInfoByMobile(String mobile) {
        return null;
    }

    @Override
    public Boolean create(UserEntity userEntity) {return false; }

    @Override
    public void delete(UserEntity userEntity) {

    }

    @Override
    public List<UserByRoleVO> getUserByRoleList(String organizeId) {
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

    @Override
    public ActionResult<PageListVO<UserListVO>> getUserListForTenant(@PathVariable("tenantId") String tenantId, PaginationUser pagination) {
       String a="1";
        return null;
    }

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
}

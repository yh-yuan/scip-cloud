package scip.permission.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.Page;
import scip.base.Pagination;
import scip.base.vo.DownloadVO;
import scip.intercept.IgnoreTenant;
import scip.permission.entity.UserEntity;
import scip.permission.model.authorize.SaveBatchForm;
import scip.permission.model.user.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 用户信息
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface UserService extends IService<UserEntity> {

    /**
     * 列表
     *
     * @param pagination 条件
     * @return
     */
    List<UserEntity>  getList(Pagination pagination, String organizeId, Boolean flag, Boolean filter);

    /**
     * 列表
     * @param pagination 查询
     * @param organizeId 组织id
     * @param flag 是否有效
     * @param filter 是否过滤
     * @param tenantId 租户id
     * @return
     */
    List<UserEntity>  getList(Pagination pagination, String organizeId, Boolean flag, Boolean filter,String tenantId);


    /**
     * 列表，增加租户id
     * @param pagination 分页条件
     * @param organizeId 组织id
     * @param flag 是否删除
     * @param filter 是否过滤
     * @param tenantId 租户ID
     * @return
     */
    /*
    List<UserEntity>  getList(Pagination pagination, String organizeId, Boolean flag, Boolean filter,String tenantId);
*/
    /**
     * 列表
     *
     * @param pagination 条件
     * @return
     */
    List<UserEntity>  getList(Pagination pagination);

    /**
     * 通过关键字查询
     *
     * @param keyword
     * @return
     */
    List<UserEntity> getList(String keyword);

    /**
     * 通过组织id获取用户列表
     *
     * @param organizeId 组织id
     * @param keyword    关键字
     * @return
     */
    List<UserEntity> getListByOrganizeId(String organizeId, String keyword);

    /**
     * 列表
     *
     * @return
     */
    List<UserEntity> getList();

    /**
     * 用户名列表（在线开发）
     *
     * @param idList
     * @return
     */
    List<UserEntity> getUserNameList(List<String> idList);

    /**
     * 用户名列表（在线开发）
     *
     * @param idList
     * @return
     */
    List<UserEntity> getUserNameList(Set<String> idList);

    Map<String,Object> getUserMap();

    /**
     * （ name/account: id）
     * @return
     */
    Map<String,Object> getUserNameAndIdMap();

    /**
     * 通过名称查询id
     *
     * @return
     */
    UserEntity getByRealName(String realName);

    /**
     * 列表
     *
     * @param managerId 主管Id
     * @param keyword   关键字
     * @return
     */
    List<UserEntity> getListByManagerId(String managerId, String keyword);

    /**
     * 列表
     * @param managerId
     * @param keyword
     * @param tenantId
     * @return
     */
    List<UserEntity> getListByManagerIdForTenant(String managerId, String keyword,String tenantId);

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    UserEntity getInfo(String id);

    /**
     * 用户信息
     * @param id
     * @param tenantId 租户id
     * @return
     */
    @IgnoreTenant
    UserEntity getInfoForTenantId(String id,String tenantId);

    /**
     * 信息
     *
     * @param account 账户
     * @return
     */
    UserEntity getUserByAccount(String account);

    /**
     * 信息
     *
     * @param mobile 手机号码
     * @return
     */
    UserEntity getUserByMobile(String mobile);

    /**
     * 验证账户
     *
     * @param account 账户
     * @return
     */
    boolean isExistByAccount(String account);

    /**
     * 创建
     *
     * @param entity 实体对象
     */
    Boolean create(UserEntity entity) throws Exception;

    /**
     * 创建
     *
     * @param entity 实体对象
     */
    String createAndReturnId(UserEntity entity) throws Exception;

    /**
     * 创建
     *
     * @param entity 实体对象
     */
    Boolean create(UserEntity entity,String tenantId) throws Exception;

    /**
     * 更新
     *
     * @param id     主键值
     * @param entity 实体对象
     */
    Boolean update(String id, UserEntity entity) throws Exception;

    /**
     * 删除
     *
     * @param entity 实体对象
     */
    void delete(UserEntity entity);

    /**
     * 修改密码
     *
     * @param entity 实体对象
     */
    void updatePassword(UserEntity entity);

    /**
     * 查询用户名称
     *
     * @param id 主键值
     * @return
     */
    List<UserEntity> getUserName(List<String> id);

    /**
     * 候选人分页查询
     *
     * @param id
     * @param pagination
     * @param flag 是否过滤自己
     * @return
     */
    List<UserEntity> getUserNames(List<String> id, Pagination pagination, Boolean flag, Boolean enabledMark);

    /**
     * 查询出分页被禁用的账号
     *
     * @param id 主键值
     * @return
     */
    List<UserEntity> getUserList(List<String> id);

    /**
     * 通过account返回user实体
     *
     * @param account 账户
     * @return
     */
    UserEntity getUserEntity(String account);

    /**
     * 获取用户id
     *
     * @return
     */
    List<String> getListId();

    /**
     * 添加岗位或角色成员
     *
     * @param entity
     */
    void update(UserEntity entity, String type);

    /**
     * 添加岗位或角色成员
     *
     * @param entity
     */
    void updateLastTime(UserEntity entity, String type);

    /**
     * 判断是否为自己的下属
     *
     * @param id
     * @param managerId
     * @return
     */
    boolean isSubordinate(String id, String managerId);
    boolean isSubordinate(String id, String managerId,String tenantId);


    /**
     * 导出Excel
     *
     * @param dataType
     * @param selectKey
     * @param pagination
     * @return
     */
    DownloadVO exportExcel(String dataType, String selectKey, PaginationUser pagination);

    /**
     * 导入预览
     *
     * @param personList
     * @return
     */
    Map<String, Object> importPreview(List<UserExportVO> personList);

    /**
     * 导入数据
     *
     * @param dataList 数据源
     */
    UserImportVO importData(List<UserExportVO> dataList);
    UserImportVO importData(List<UserExportVO> dataList,String tenantId);


    /**
     * 通过组织id获取上级id集合
     *
     * @param organizeId
     * @param organizeParentIdList
     */
    void getOrganizeIdTree(String organizeId, StringBuffer organizeParentIdList);

    /**
     * 导出错误报告
     *
     * @param dataList
     * @return
     */
    DownloadVO exportExceptionData(List<UserExportVO> dataList);
    DownloadVO exportExceptionData(List<UserExportVO> dataList,String tenantId);

    /**
     * 候选人分页查询
     *
     * @param id
     * @param pagination
     * @return
     */
    List<UserEntity> getUserName(List<String> id, Pagination pagination);

    /**
     * 根据角色ID获取所在组织下的所有成员
     * @param roleId 角色ID
     * @return
     */
    List<UserEntity> getListByRoleId(String roleId);


    /**
     * 删除在线的角色用户
     */
    Boolean delCurRoleUser(List<String> objectIdAll);

    Boolean delCurUser(String... userIds);

    /**
     * 删除在线用户
     * @param userId userId
     * @param tenantId 租户id
     * @return
     */
    Boolean delCurUserForTenant(String userId,String tenantId);

    /**
     * 获取系统管理员
     * @return
     */
    List<UserEntity> getAdminList();

    /**
     * 设置系统管理员
     *
     * @param adminIds
     * @return
     */
    Boolean setAdminListByIds(List<String> adminIds);

    /**
     * 获取用户信息
     *
     *
     * @param orgIdList
     * @param keyword
     * @return
     */
    List<UserEntity> getList(List<String> orgIdList, String keyword);

    /**
     * 列表
     *
     * @param pagination 条件
     * @param filterCurrentUser
     * @return
     */
    List<UserEntity>  getList(Pagination pagination, Boolean filterCurrentUser);

    /**
     * 获取用户下拉框列表
     */
    List<UserByRoleVO> getListByAuthorize(String organizeId, Page page);
    List<UserByRoleVO> getListByAuthorize(String organizeId, Page page,String tenantId);


    /**
     * 得到用户关系
     *
     * @param userIds
     * @return
     */
    List<String> getUserIdList(List<String> userIds);


    /**
     * 删除角色被覆盖的数据权限
     */
    void delResourceByRole(SaveBatchForm saveBatchForm);

    /**
     * 按照租户id导出excle
     * @param dataType 数据类型
     * @param selectKey 导出字段
     * @param pagination 分页
     * @param tenantId 租户id
     * @return
     */
    DownloadVO exportExcelForTenant(String dataType, String selectKey, PaginationUser pagination, String tenantId);

    /**
     * 租户管理员列表
     * @param pagination 分页
     * @param organizeId 组织id
     * @param flag 是否
     * @param filter 是否
     * @param tenantId 租户id
     * @return
     */
    List<UserEntity> getListForTenant(PaginationUser pagination, String organizeId, boolean flag, boolean filter, String tenantId);

    /**
     * 根据 单位或者部门获取用户列表
     * @param orgId
     * @param deptId
     * @return
     */
    List<UserInfoVO> getUserListByOrgOrDept(String orgId, String deptId);
}

package scip.permission.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.ActionResult;
import scip.permission.entity.OrganizeEntity;
import scip.permission.model.organize.OrganizeDepartListVO;
import scip.permission.model.organize.OrganizeModel;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 组织机构
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface OrganizeService extends IService<OrganizeEntity> {

    /**
     * 列表
     *
     * @return
     */
    List<OrganizeEntity> getListAll(List<String> idAll, String keyWord);

    /**
     * 查询所有
     */
    List<OrganizeEntity> getAllCompanyList(String keyWord);

    /**
     * 列表
     *
     * @return
     */
    List<OrganizeEntity> getParentIdList(String id);

    /**
     * 列表
     * @return
     */
    List<OrganizeEntity> getList();

    /**
     * 列表
     * @param tenantId
     * @return
     */
    List<OrganizeEntity> getListForTenant(String tenantId);

    /**
     * 列表(有效的组织)
     *
     * @return
     */
    List<OrganizeEntity> getListById(Boolean enable);

    /**
     * 列表
     *
     * @param fullName 组织名称
     * @return
     */
    OrganizeEntity getIdListByFullName(String fullName);

    /**
     * 列表
     *
     * @return
     */
    List<OrganizeEntity> getList(String keyword);

    /**
     * 获取部门名列表(在线开发转换数据使用)
     *
     * @return
     */
    List<OrganizeEntity> getOrgEntityList(List<String> idList, Boolean enable);

    /**
     * 获取部门名列表(在线开发转换数据使用)
     *
     * @return
     */
    List<OrganizeEntity> getOrgEntityList(Set<String> idList);

    /**
     * 全部组织（id : name）
     * @return
     */
    Map<String, Object> getOrgMap();

    /**
     * 全部组织（Encode/name : id）
     * @return
     * @param type
     */
    Map<String, Object> getOrgEncodeAndName(String type);

    /**
     * 全部组织（name : id）
     * @return
     * @param type
     */
    Map<String, Object> getOrgNameAndId(String type);

    /**
     * 获取redis存储的部门信息
     *
     * @return
     */
    List<OrganizeEntity> getOrgRedisList();

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    OrganizeEntity getInfo(String id);


    /**
     * 信息
     *
     * @param id 主键值
     * @param tenantId 租户id
     * @return
     */
    OrganizeEntity getInfo(String id,String tenantId);

    /**
     * 通过名称查询id
     *
     * @param fullName 名称
     * @return
     */
    OrganizeEntity getByFullName(String fullName);

    /**
     * 验证名称
     *
     * @param entity
     * @param isCheck  组织名称是否不分级判断
     * @param isFilter 是否需要过滤id
     * @return
     */
    boolean isExistByFullName(OrganizeEntity entity, boolean isCheck, boolean isFilter);

    /**
     * 获取父级id
     *
     * @param organizeId           组织id
     * @param organizeParentIdList 父级id集合
     */
    void getOrganizeIdTree(String organizeId, List<String> organizeParentIdList);

    /**
     * 获取父级id
     *
     * @param organizeId           组织id
     * @param organizeParentIdList 父级id集合
     */
    void getOrganizeId(String organizeId, List<OrganizeEntity> organizeParentIdList);

    /**
     * 验证编码
     *
     * @param enCode
     * @param id
     * @return
     */
    boolean isExistByEnCode(String enCode, String id);

    /**
     * 创建
     *
     * @param entity 实体对象
     */
    String create(OrganizeEntity entity);

    /**
     * 更新
     *
     * @param id     主键值
     * @param entity 实体对象
     */
    boolean update(String id, OrganizeEntity entity);

    /**
     * 通过父级id修改父级组织树
     *
     * @param entity
     * @param category
     */
    void update(OrganizeEntity entity, String category);

    /**
     * 删除
     *
     * @param orgId 实体对象
     */
    ActionResult<String> delete(String orgId);

    /**
     * 上移
     *
     * @param id 主键值
     */
    boolean first(String id);

    /**
     * 下移
     *
     * @param id 主键值
     */
    boolean next(String id);

    /**
     * 判断是否允许删除
     *
     * @param orgId 主键值
     * @return
     */
    String allowDelete(String orgId);

    /**
     * 获取名称
     *
     * @return
     */
    List<OrganizeEntity> getOrganizeName(List<String> id);
    List<OrganizeEntity> getOrganizeNameForTenant(List<String> id,String tenantId);


    /**
     * 获取名称
     *
     * @return
     */
    List<OrganizeEntity> getOrganizeName(List<String> id, String keyword);

    /**
     * @param organizeParentId 父id
     * @return List<String> 接收子结构
     */
    List<String> getOrganize(String organizeParentId);

    /**
     * 获取所有当前用户的组织及子组织
     *
     * @param organizeId
     * @return
     */
    List<String> getUnderOrganizations(String organizeId);

    List<String> getUnderOrganizations(String organizeId, List<OrganizeEntity> organizeEntities);

    /**
     * 获取所有当前用户的组织及子组织
     *
     * @param organizeId
     * @return
     */
    List<OrganizeEntity> getUnderOrganizationInfos(String organizeId,String organizationId);

    /**
     * 获取所有当前用户的组织及子组织
     *
     * @param organizeId 组织id
     * @param tenantId 租户id
     * @return
     */
    List<String> getUnderOrganizations(String organizeId,String tenantId);
    /**
     * 获取所有当前用户的组织及子组织 (有分级权限验证)
     *
     * @param organizeId
     * @return
     */
    List<String> getUnderOrganizationss(String organizeId);


    /**
     * 获取所有当前用户的组织及子组织 (有分级权限验证)
     * @param organizeId 组织id
     * @param tenantId 租户id
     * @return
     */
    List<String> getUnderOrganizationss(String organizeId,String tenantId);

    /**
     * 通过名称获取组织列表
     *
     * @param fullName
     * @return
     */
    List<OrganizeEntity> getListByFullName(String fullName);

    List<OrganizeEntity> getListByFullName(String fullName,String tenantId);

    /**
     * 通过id判断是否有子集
     *
     * @param id    主键
     * @return
     */
    List<OrganizeEntity> getListByParentId(String id);

    /**
     * 获取用户所有所在组织
     *
     * @return 组织对象集合
     */
    List<OrganizeEntity> getAllOrgByUserId(String userId);

    /**
     * 获取名称
     *
     * @return
     */
    List<OrganizeEntity> getOrganizeNameSort(List<String> id);

    /**
     * 通过组织id树获取名称
     *
     * @param orgIdTree 组织id树
     * @param regex 分隔符
     * @return 组织对象集合
     */
    String getFullNameByOrgIdTree(String orgIdTree, String regex, Map<String, OrganizeModel> organizeEntityMap);


    String getFullNameByOrgIdTree(String orgIdTree, String regex);

    /**
     * 通过组织id树获取名称
     *
     * @param orgIdTree 组织id树
     * @param regex 分隔符
     * @param tenantId 租户id
     * @return 组织对象集合
     */
    String getFullNameByOrgIdTree(String orgIdTree, String regex,String tenantId);

    /**
     * 查询用户的所属公司下的部门
     *
     * @return
     */
    List<OrganizeEntity> getDepartmentAll(String organizeId);

    /**
     * 获取所在公司
     *
     * @param organizeId
     * @return
     */
    OrganizeEntity getOrganizeCompany(String organizeId);

    /**
     * 获取所在公司下部门
     *
     * @return
     */
    void getOrganizeDepartmentAll(String organize, List<OrganizeEntity> list);

    /**
     * 获取顶级组织
     *
     * @return
     */
    List<OrganizeEntity> getOrganizeByParentId();

    /**
     * 向上递归取组织id
     * @param orgID
     * @return
     */
    List<String> upWardRecursion(List<String> orgIDs, String orgID);

    /**
     * 获取组织id树
     *
     * @param entity
     * @return
     */
    List<String> getOrgIdTree(OrganizeEntity entity);

    /**
     **获取当前组织下的部门信息
     * @param organizeId
     * @return
     */
    List<OrganizeEntity> getUnderDeptment(String organizeId);

    List<OrganizeDepartListVO> getChildDepartment(String organizeId);

    List<OrganizeEntity>  getOrgListByTreeId(String orgId);

    OrganizeEntity getParentOrgByIds(String ids);


    List<OrganizeEntity> getOrgListByParentId(String orgId);
}

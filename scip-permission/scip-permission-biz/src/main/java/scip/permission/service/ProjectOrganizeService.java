package scip.permission.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.ActionResult;
import scip.permission.entity.ProjectOrganizeEntity;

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
public interface ProjectOrganizeService extends IService<ProjectOrganizeEntity> {

    /**
     * 列表
     *
     * @return
     */
    List<ProjectOrganizeEntity> getListAll(List<String> idAll, String keyWord);

    /**
     * 查询所有
     */
    List<ProjectOrganizeEntity> getAllCompanyList(String keyWord);

    /**
     * 列表
     *
     * @return
     */
    List<ProjectOrganizeEntity> getParentIdList(String id);

    /**
     * 列表
     *
     * @return
     */
    List<ProjectOrganizeEntity> getList();

    /**
     * 列表(有效的组织)
     *
     * @return
     */
    List<ProjectOrganizeEntity> getListById(Boolean enable);

    /**
     * 列表
     *
     * @param fullName 组织名称
     * @return
     */
    ProjectOrganizeEntity getIdListByFullName(String fullName);

    /**
     * 列表
     *
     * @return
     */
    List<ProjectOrganizeEntity> getList(String keyword);

    /**
     * 获取部门名列表(在线开发转换数据使用)
     *
     * @return
     */
    List<ProjectOrganizeEntity> getOrgEntityList(List<String> idList, Boolean enable);

    /**
     * 获取部门名列表(在线开发转换数据使用)
     *
     * @return
     */
    List<ProjectOrganizeEntity> getOrgEntityList(Set<String> idList);


    ProjectOrganizeEntity getOneByFCategoryAndFEnCode(String fCategory, String fEnCode);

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
    List<ProjectOrganizeEntity> getOrgRedisList();

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    ProjectOrganizeEntity getInfo(String id);

    /**
     * 通过名称查询id
     *
     * @param fullName 名称
     * @return
     */
    ProjectOrganizeEntity getByFullName(String fullName);

    /**
     * 验证名称
     *
     * @param entity
     * @param isCheck  组织名称是否不分级判断
     * @param isFilter 是否需要过滤id
     * @return
     */
    boolean isExistByFullName(ProjectOrganizeEntity entity, boolean isCheck, boolean isFilter);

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
    void getOrganizeId(String organizeId, List<ProjectOrganizeEntity> organizeParentIdList);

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
    void create(ProjectOrganizeEntity entity);

    /**
     * 更新
     *
     * @param id     主键值
     * @param entity 实体对象
     */
    boolean update(String id, ProjectOrganizeEntity entity);

    /**
     * 通过父级id修改父级组织树
     *
     * @param entity
     * @param category
     */
    void update(ProjectOrganizeEntity entity, String category);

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
    List<ProjectOrganizeEntity> getOrganizeName(List<String> id);

    /**
     * 获取名称
     *
     * @return
     */
    List<ProjectOrganizeEntity> getOrganizeName(List<String> id, String keyword);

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

    /**
     * 获取所有当前用户的组织及子组织 (有分级权限验证)
     *
     * @param organizeId
     * @return
     */
    List<String> getUnderOrganizationss(String organizeId);

    /**
     * 通过名称获取组织列表
     *
     * @param fullName
     * @return
     */
    List<ProjectOrganizeEntity> getListByFullName(String fullName);

    /**
     * 通过id判断是否有子集
     *
     * @param id    主键
     * @return
     */
    List<ProjectOrganizeEntity> getListByParentId(String id);

    /**
     * 获取用户所有所在组织
     *
     * @return 组织对象集合
     */
    List<ProjectOrganizeEntity> getAllOrgByUserId(String userId);

    /**
     * 获取名称
     *
     * @return
     */
    List<ProjectOrganizeEntity> getOrganizeNameSort(List<String> id);

    /**
     * 通过组织id树获取名称
     *
     * @param orgIdTree 组织id树
     * @param regex 分隔符
     * @return 组织对象集合
     */
    String getFullNameByOrgIdTree(String orgIdTree, String regex);

    /**
     * 查询用户的所属公司下的部门
     *
     * @return
     */
    List<ProjectOrganizeEntity> getDepartmentAll(String organizeId);

    /**
     * 获取所在公司
     *
     * @param organizeId
     * @return
     */
    ProjectOrganizeEntity getOrganizeCompany(String organizeId);

    /**
     * 获取所在公司下部门
     *
     * @return
     */
    void getOrganizeDepartmentAll(String organize, List<ProjectOrganizeEntity> list);

    /**
     * 获取顶级组织
     *
     * @return
     */
    List<ProjectOrganizeEntity> getOrganizeByParentId();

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
    List<String> getOrgIdTree(ProjectOrganizeEntity entity);

}

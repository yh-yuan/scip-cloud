package scip.permission.service;


import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.Pagination;
import scip.permission.entity.ProjectOrganizeAdministratorEntity;
import scip.permission.entity.ProjectOrganizeEntity;
import scip.permission.model.projectorganize.ProjectOrganizeAdministratorListVo;

import java.util.List;

/**
 *
 * 机构分级管理员
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface ProjectOrganizeAdministratorService extends IService<ProjectOrganizeAdministratorEntity> {



    /**
     * 获取 机构分级管理员信息
     * @param userId
     * @param ProjectOrganizeId
     * @return
     */
    ProjectOrganizeAdministratorEntity getOne(String userId, String ProjectOrganizeId);

    /**
     * 根据userId获取列表
     * @param userId
     * @return
     */
    List<ProjectOrganizeAdministratorEntity> getProjectOrganizeAdministratorEntity(String userId);

    /**
     * 新建
     * @param entity  实体对象
     */
    void create(ProjectOrganizeAdministratorEntity entity);

    /**
     * 更新
     * @param id     主键值
     * @param entity 实体对象
     */
    boolean update(String id, ProjectOrganizeAdministratorEntity entity);

    /**
     * 删除
     * @param userId 用户id
     */
    boolean deleteByUserId(String userId);

    /**
     * 删除
     * @param entity 实体对象
     */
    void delete(ProjectOrganizeAdministratorEntity entity);

    /**
     * 获取 ProjectOrganizeAdminIsTratorEntity 信息
     * @param id 主键值
     * @return
     */
    ProjectOrganizeAdministratorEntity getInfo(String id);

    /**
     * 获取 ProjectOrganizeAdminIsTratorEntity 信息
     * @param ProjectOrganizeId 机构主键值
     * @return
     */
    ProjectOrganizeAdministratorEntity getInfoByProjectOrganizeId(String ProjectOrganizeId);

    /**
     * 获取 ProjectOrganizeAdminIsTratorEntity 列表
     * @param ProjectOrganizeIdList 机构主键值
     * @return
     */
    List<ProjectOrganizeAdministratorEntity> getListByProjectOrganizeId(List<String> ProjectOrganizeIdList);

    /**
     * 获取二级管理员列表
     *
     * @param pagination 分页参数
     * @return
     */
    List<ProjectOrganizeAdministratorListVo> getList(Pagination pagination);

    List<ProjectOrganizeEntity> getListByAuthorize();

    /**
     * 获取
     * @param userID
     * @return
     */
    List<ProjectOrganizeAdministratorEntity> getListByUserID(String userID);
}

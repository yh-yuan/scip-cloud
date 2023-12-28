package scip.permission.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.base.Pagination;
import scip.database.util.DataSourceUtil;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.ProjectOrganizeAdministratorEntity;
import scip.permission.entity.ProjectOrganizeEntity;
import scip.permission.entity.UserEntity;
import scip.permission.entity.UserRelationEntity;
import scip.permission.mapper.ProjectOrganizeAdminIsTratorMapper;
import scip.permission.model.projectorganize.ProjectOrganizeAdministratorListVo;
import scip.permission.service.ProjectOrganizeAdministratorService;
import scip.permission.service.ProjectOrganizeService;
import scip.permission.service.UserRelationService;
import scip.permission.service.UserService;
import scip.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 机构分级管理员
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Service
public class ProjectOrganizeAdministratorServiceImpl extends ServiceImpl<ProjectOrganizeAdminIsTratorMapper, ProjectOrganizeAdministratorEntity> implements ProjectOrganizeAdministratorService {

    @Autowired
    private UserProvider userProvider;
    @Autowired
    private ProjectOrganizeService ProjectOrganizeService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRelationService userRelationService;
    @Autowired
    private DataSourceUtil dataSourceUtil;


    @Override
    public ProjectOrganizeAdministratorEntity getOne(String userId, String organizeId) {
        QueryWrapper<ProjectOrganizeAdministratorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeAdministratorEntity::getUserId, userId);
        queryWrapper.lambda().eq(ProjectOrganizeAdministratorEntity::getOrganizeId, organizeId);
        // 排序
        queryWrapper.lambda().orderByAsc(ProjectOrganizeAdministratorEntity::getSortCode)
                .orderByDesc(ProjectOrganizeAdministratorEntity::getCreatorTime);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<ProjectOrganizeAdministratorEntity> getProjectOrganizeAdministratorEntity(String userId) {
        QueryWrapper<ProjectOrganizeAdministratorEntity> queryWrapper = new QueryWrapper<>();
        if ("Oracle".equals(dataSourceUtil.getDbType()) || "DM".equals(dataSourceUtil.getDbType())) {
            queryWrapper.eq("dbms_lob.substr(F_USERID)", userId);
        } else {
            queryWrapper.lambda().eq(ProjectOrganizeAdministratorEntity::getUserId, userId);
        }
        // 排序
        queryWrapper.lambda().orderByAsc(ProjectOrganizeAdministratorEntity::getSortCode)
                .orderByDesc(ProjectOrganizeAdministratorEntity::getCreatorTime);
        List<ProjectOrganizeAdministratorEntity> list = this.list(queryWrapper);
        return list;
    }

    @Override
    @Transactional
    public void create(ProjectOrganizeAdministratorEntity entity) {
        // 判断是新建还是删除
        QueryWrapper<ProjectOrganizeAdministratorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeAdministratorEntity::getOrganizeId, entity.getOrganizeId());
        if ("Oracle".equals(dataSourceUtil.getDbType()) || "DM".equals(dataSourceUtil.getDbType())) {
            queryWrapper.eq("dbms_lob.substr(F_USERID)", entity.getUserId());
        } else {
            queryWrapper.lambda().eq(ProjectOrganizeAdministratorEntity::getUserId, entity.getUserId());
        }
        // 查出数据是否重复
        ProjectOrganizeAdministratorEntity administratorEntity = this.getOne(queryWrapper);
        if (administratorEntity == null) {
            entity.setId(RandomUtil.uuId());
            entity.setCreatorUserId(UserProvider.getLoginUserId());
            entity.setCreatorTime(new Date());
        } else {
            entity.setId(administratorEntity.getId());
            entity.setCreatorUserId(UserProvider.getLoginUserId());
            entity.setLastModifyTime(new Date());
        }
        this.saveOrUpdate(entity);
    }

    @Override
    public boolean update(String ProjectOrganizeId, ProjectOrganizeAdministratorEntity entity) {
        entity.setId(entity.getId());
        entity.setLastModifyTime(DateUtil.getNowDate());
        entity.setLastModifyUserId(UserProvider.getLoginUserId());
        return this.updateById(entity);
    }

    @Override
    public boolean deleteByUserId(String userId) {
        QueryWrapper<ProjectOrganizeAdministratorEntity> queryWrapper = new QueryWrapper<>();
        if ("DM".equals(dataSourceUtil.getDbType())) {
            queryWrapper.eq("dbms_lob.substr(F_USERID)", userId);
        } else {
            queryWrapper.lambda().eq(ProjectOrganizeAdministratorEntity::getUserId, userId);
        }
        return this.remove(queryWrapper);
    }

    @Override
    public ProjectOrganizeAdministratorEntity getInfo(String id) {
        QueryWrapper<ProjectOrganizeAdministratorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeAdministratorEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public void delete(ProjectOrganizeAdministratorEntity entity) {
        this.removeById(entity.getId());
    }

    @Override
    public ProjectOrganizeAdministratorEntity getInfoByProjectOrganizeId(String organizeId) {
        QueryWrapper<ProjectOrganizeAdministratorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeAdministratorEntity::getOrganizeId, organizeId);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<ProjectOrganizeAdministratorEntity> getListByProjectOrganizeId(List<String> organizeIdList) {
        QueryWrapper<ProjectOrganizeAdministratorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(ProjectOrganizeAdministratorEntity::getOrganizeId, organizeIdList);
        return this.list(queryWrapper);
    }

    @Override
    public List<ProjectOrganizeAdministratorListVo> getList(Pagination pagination) {
        List<ProjectOrganizeAdministratorEntity> list = getProjectOrganizeAdministratorEntity(UserProvider.getLoginUserId());
        List<String> ProjectOrganizeIdList = new ArrayList<>(16);
        // 存放所有的有资格管理的组织id
        if (userProvider.get().getIsAdministrator()) {
            ProjectOrganizeIdList = ProjectOrganizeService.getListById(true).stream().map(ProjectOrganizeEntity::getId).collect(Collectors.toList());
        } else {
            Set<String> orgId = new HashSet<>(16);
            // 判断自己是哪些组织的管理员
            list.stream().forEach(t-> {
                if (t != null) {
                    // t.getThisLayerAdd() == 1 || t.getThisLayerEdit() == 1 || t.getThisLayerDelete() == 1 || (StringUtil.isNotEmpty(String.valueOf(t.getSubLayerSelect())) && t.getThisLayerSelect() == 1)
                    if (t.getSubLayerSelect() != null && t.getThisLayerSelect() == 1) {
                        orgId.add(t.getOrganizeId());
                    }
                    // t.getSubLayerAdd() == 1 || t.getSubLayerEdit() == 1 || t.getSubLayerDelete() == 1 || (StringUtil.isNotEmpty(String.valueOf(t.getSubLayerSelect())) && t.getSubLayerSelect() == 1)
                    if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
                        List<String> underOrganizations = ProjectOrganizeService.getUnderOrganizations(t.getOrganizeId());
                        orgId.addAll(underOrganizations);
                    }
                }
            });
            ProjectOrganizeIdList = new ArrayList<>(orgId);
        }
        if (ProjectOrganizeIdList.size() < 1) {
            ProjectOrganizeIdList.add("");
        }
        List<ProjectOrganizeAdministratorEntity> list1 = getListByProjectOrganizeId(ProjectOrganizeIdList);
        List<String> userIdList = list1.stream().map(ProjectOrganizeAdministratorEntity::getUserId).distinct().collect(Collectors.toList());
        List<String> finalProjectOrganizeIdList = ProjectOrganizeIdList;
        List<String> userLists = new ArrayList<>();
        List<String> finalUserLists = userLists;
        userIdList.forEach(t -> {
            List<String> collect = userRelationService.getListByUserId(t).stream().filter(ur -> PermissionConst.ORGANIZE.equals(ur.getObjectType())).map(UserRelationEntity::getObjectId).collect(Collectors.toList());
            List<String> collect1 = finalProjectOrganizeIdList.stream().filter(collect::contains).collect(Collectors.toList());
            if (collect1.size() > 0) {
                finalUserLists.add(t);
            }
        });
        userLists = userLists.stream().distinct().collect(Collectors.toList());
        List<UserEntity> userList = userService.getUserNames(userLists, pagination, true, false);
        userList.forEach(t -> {
            // 创建时间
            Date date = getProjectOrganizeAdministratorEntity(t.getId()).stream().sorted(Comparator.comparing(ProjectOrganizeAdministratorEntity::getCreatorTime)).map(ProjectOrganizeAdministratorEntity::getCreatorTime).findFirst().orElse(null);
            t.setCreatorTime(date);
            // 所属组织
            List<UserRelationEntity> orgRelationByUserId = userRelationService.getAllOrgRelationByUserId(t.getId());
            StringBuilder orgName = new StringBuilder();
            orgRelationByUserId.stream().forEach(or -> {
                ProjectOrganizeEntity projectOrganizeEntity = ProjectOrganizeService.getInfo(or.getObjectId());
                if (projectOrganizeEntity != null && StringUtil.isNotEmpty(projectOrganizeEntity.getOrganizeIdTree())) {
                    String fullNameByOrgIdTree = ProjectOrganizeService.getFullNameByOrgIdTree(projectOrganizeEntity.getOrganizeIdTree(), "/");
                    orgName.append("," + fullNameByOrgIdTree);
                }
            });
            // 组织名称
            String org = orgName.length() > 0 ? orgName.toString().replaceFirst(",", "") : "";
            t.setOrganizeId(org);
        });
        // 处理所属组织和创建时间
        List<ProjectOrganizeAdministratorListVo> jsonToList = JsonUtil.getJsonToList(userList, ProjectOrganizeAdministratorListVo.class);
        jsonToList = jsonToList.stream().filter(t -> t != null && t.getCreatorTime() != null).sorted(Comparator.comparing(ProjectOrganizeAdministratorListVo::getCreatorTime).reversed()).collect(Collectors.toList());
        return jsonToList;
    }

    @Override
    public List<ProjectOrganizeEntity> getListByAuthorize() {
        // 通过权限转树
        List<ProjectOrganizeAdministratorEntity> listss = getProjectOrganizeAdministratorEntity(UserProvider.getLoginUserId());
        Set<String> orgIds = new HashSet<>(16);
        // 判断自己是哪些组织的管理员
        listss.stream().forEach(t-> {
            if (t != null) {
                if (t.getThisLayerSelect() != null && t.getThisLayerSelect() == 1) {
                    orgIds.add(t.getOrganizeId());
                }
                if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
                    List<String> underOrganizations = ProjectOrganizeService.getUnderOrganizations(t.getOrganizeId());
                    orgIds.addAll(underOrganizations);
                }
            }
        });
        List<String> list1 = new ArrayList<>(orgIds);
        // 得到所有有权限的组织
        List<ProjectOrganizeEntity> ProjectOrganizeName = ProjectOrganizeService.getOrganizeName(list1);
        return ProjectOrganizeName;
    }

    @Override
    public List<ProjectOrganizeAdministratorEntity> getListByUserID(String userID) {
        QueryWrapper<ProjectOrganizeAdministratorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeAdministratorEntity::getUserId, userID);
        List<ProjectOrganizeAdministratorEntity> list = this.list(queryWrapper);
        return list;
    }

}

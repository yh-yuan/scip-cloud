package scip.permission.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.*;
import scip.permission.mapper.OrganizeRelationMapper;
import scip.permission.mapper.ProjectOrganizeRelationMapper;
import scip.permission.service.*;
import scip.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 组织关系 服务实现类
 * </p>
 *
 * @author YanYu
 * @since 2022-01-19
 */
@Service
public class ProjectOrganizeRelationServiceImpl extends ServiceImpl<ProjectOrganizeRelationMapper, ProjectOrganizeRelationEntity> implements ProjectOrganizeRelationService {

    @Autowired
    RoleService roleService;
    @Autowired
    PositionService positionService;
    @Autowired
    UserRelationService userRelationService;
    @Autowired
    UserService userService;
    @Autowired
    AuthorizeService authorizeService;

    @Override
    public List<ProjectOrganizeRelationEntity> getRelationListByOrganizeId(List<String> organizeIds) {
        QueryWrapper<ProjectOrganizeRelationEntity> query = new QueryWrapper<>();
        // 查询组织关系表集合
        query.lambda().eq(ProjectOrganizeRelationEntity::getObjectType, PermissionConst.ROLE);
        if(organizeIds.size() == 0){
            organizeIds.add("");
        }
        query.lambda().in(ProjectOrganizeRelationEntity::getOrganizeId, organizeIds);
        query.lambda().orderByDesc(ProjectOrganizeRelationEntity::getCreatorTime);
        return this.list(query);
    }

    @Override
    public List<ProjectOrganizeRelationEntity> getRelationListByOrganizeId(List<String> organizeIds, String objectType) {
        QueryWrapper<ProjectOrganizeRelationEntity> query = new QueryWrapper<>();
        // 查询组织关系表集合
        query.lambda().eq(ProjectOrganizeRelationEntity::getObjectType, objectType);
        if(organizeIds.size() > 0){
            query.lambda().in(ProjectOrganizeRelationEntity::getOrganizeId, organizeIds);
        } else {
            organizeIds.add("");
            query.lambda().in(ProjectOrganizeRelationEntity::getOrganizeId, organizeIds);
        }
        query.lambda().orderByDesc(ProjectOrganizeRelationEntity::getCreatorTime);
        return this.list(query);
    }

    @Override
    public List<String> getPositionListByOrganizeId(List<String> organizeIds) {
        if(organizeIds.size() > 0){
            QueryWrapper<ProjectOrganizeRelationEntity> query = new QueryWrapper<>();
            // 查询组织关系表集合
            query.lambda().eq(ProjectOrganizeRelationEntity::getObjectType, PermissionConst.POSITION);
            query.lambda().in(ProjectOrganizeRelationEntity::getOrganizeId, organizeIds);
            query.lambda().orderByDesc(ProjectOrganizeRelationEntity::getCreatorTime);
            return this.list(query).stream().map(ProjectOrganizeRelationEntity::getObjectId).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    @Override
    public List<ProjectOrganizeRelationEntity> getRelationListByRoleId(String roleId) {
        QueryWrapper<ProjectOrganizeRelationEntity> query = new QueryWrapper<>();
        // 查询组织关系表集合
        query.lambda().eq(ProjectOrganizeRelationEntity::getObjectType, PermissionConst.ROLE);
        query.lambda().in(ProjectOrganizeRelationEntity::getObjectId, roleId);
        query.lambda().orderByDesc(ProjectOrganizeRelationEntity::getCreatorTime);
        return this.list(query);
    }

    @Override
    public List<ProjectOrganizeRelationEntity> getRelationListByRoleIdList(List<String> roleId) {
        QueryWrapper<ProjectOrganizeRelationEntity> query = new QueryWrapper<>();
        // 查询组织关系表集合
        query.lambda().eq(ProjectOrganizeRelationEntity::getObjectType, PermissionConst.ROLE);
        query.lambda().in(ProjectOrganizeRelationEntity::getObjectId, roleId);
        query.lambda().orderByDesc(ProjectOrganizeRelationEntity::getCreatorTime);
        return this.list(query);
    }

    @Override
    public Boolean existByRoleIdAndOrgId(String roleId, String organizeId) {
        QueryWrapper<ProjectOrganizeRelationEntity> query = new QueryWrapper<>();
        query.lambda().eq(ProjectOrganizeRelationEntity::getObjectType, PermissionConst.ROLE);
        query.lambda().in(ProjectOrganizeRelationEntity::getObjectId, roleId);
        query.lambda().in(ProjectOrganizeRelationEntity::getOrganizeId, organizeId);
        return count(query) > 0;
    }

    @Override
    public Boolean existByObjTypeAndOrgId(String objectType, String organizeId) {
        return existByObjAndOrgId(objectType, null, organizeId);
    }

    @Override
    public Boolean existByObjAndOrgId(String objectType, String objId, String organizeId) {
        QueryWrapper<ProjectOrganizeRelationEntity> query = new QueryWrapper<>();
        query.lambda().eq(ProjectOrganizeRelationEntity::getObjectType, objectType);
        if(StringUtil.isNotEmpty(objId)){
            query.lambda().eq(ProjectOrganizeRelationEntity::getObjectId, objId);
        }
        query.lambda().in(ProjectOrganizeRelationEntity::getOrganizeId, organizeId);
        return count(query) > 0;
    }


    @Override
    public List<ProjectOrganizeRelationEntity> getRelationListByType(String objectType) {
        QueryWrapper<ProjectOrganizeRelationEntity> query = new QueryWrapper<>();
        // 查询组织关系表集合
        query.lambda().eq(ProjectOrganizeRelationEntity::getObjectType, objectType);
        return this.list(query);
    }

    @Override
    public List<ProjectOrganizeRelationEntity> getListByTypeAndOrgId(String objectType, String orgId) {
        QueryWrapper<ProjectOrganizeRelationEntity> query = new QueryWrapper<>();
        // 查询组织关系表集合
        query.lambda().eq(ProjectOrganizeRelationEntity::getObjectType, objectType).eq(ProjectOrganizeRelationEntity::getOrganizeId, orgId);
        return this.list(query);
    }

    @Override
    public Boolean deleteAllByRoleId(String roleId) {
        QueryWrapper<ProjectOrganizeRelationEntity> query = new QueryWrapper<>();
        query.lambda().eq(ProjectOrganizeRelationEntity::getObjectType, PermissionConst.ROLE);
        query.lambda().eq(ProjectOrganizeRelationEntity::getObjectId, roleId);
        return this.remove(query);
    }

    @Override
    public Boolean deleteAllByRoleIdIn(Collection<String> roleIds) {
        QueryWrapper<ProjectOrganizeRelationEntity> query = new QueryWrapper<>();
        query.lambda().eq(ProjectOrganizeRelationEntity::getObjectType, PermissionConst.ROLE);
        query.lambda().in(ProjectOrganizeRelationEntity::getObjectId, roleIds);
        return this.remove(query);
    }

    /*========================== 自动切换岗位，组织相关 ==============================*/


    @Override
    public String autoGetMajorPositionId(String userId, String currentMajorOrgId, String currentMajorPosId){
        // 属于该该组织底下的岗位
        List<PositionEntity> positionList = positionService.getListByOrgIdAndUserId(currentMajorOrgId, userId);
        if(positionList.size() > 0){
            // 默认岗位是否在此组织内，若存在不做切换
            if(positionList.stream().anyMatch(p -> p.getId().equals(currentMajorPosId))){
                return currentMajorPosId;
            }else{
                // 默认第一个岗位
                return positionList.get(0).getId();
            }
        }
        return "";
    }

    @Override
    public String autoGetMajorOrganizeId(String userId, List<String> userAllOrgIds, String currentMajorOrgId){
        if(userAllOrgIds.size() > 0){
            if (userAllOrgIds.contains(currentMajorOrgId) && checkBasePermission(userId, currentMajorOrgId)) {
                // 保持原默认组织不切换
                return currentMajorOrgId;
            }else{
                // 去除原本默认组织ID
                List<String> selectOrgIds = userAllOrgIds.stream().filter(usi-> !usi.equals(currentMajorOrgId)).collect(Collectors.toList());
                // 若不存在，强制切换有基本登录权限的角色
                for (String orgId : selectOrgIds) {
                    if (this.checkBasePermission(userId, orgId)) {
                        // 这个组织ID底下角色存在基础登录权限
                        return orgId;
                    }
                }
            }
            // 随机赋值一个
            return userAllOrgIds.get(0);
        }else {
            return "";
        }
    }




    /*== 自动切换组织 ==*/

    @Override
    public void autoSetOrganize(List<String> allUpdateUserIds){
        if(allUpdateUserIds.size() > 0){
            for (UserEntity userEntity : userService.listByIds(allUpdateUserIds)) {
                String useId = userEntity.getId();
                String majorOrgId = userEntity.getOrganizeId();
                List<String> orgList = userRelationService.getListByObjectType(useId, PermissionConst.ORGANIZE)
                        .stream().map(UserRelationEntity::getObjectId).collect(Collectors.toList());
                String changeOrgId = this.autoGetMajorOrganizeId(useId, orgList, majorOrgId);
                if(!changeOrgId.equals(majorOrgId)){
                    // 切换默认组织
                    UserEntity updateUserEntity = new UserEntity();
                    updateUserEntity.setId(useId);
                    updateUserEntity.setOrganizeId(changeOrgId);
                    userService.updateById(updateUserEntity);
                }
            }
        }
    }

    @Override
    public void autoSetPosition(List<String> allUpdateUserIds){
        if(allUpdateUserIds.size() > 0){
            for (UserEntity user : userService.listByIds(allUpdateUserIds)) {
                String majorPosId = user.getPositionId();
                String changePositionId = this.autoGetMajorPositionId(user.getId(), user.getOrganizeId(), majorPosId);
                if(!changePositionId.equals(majorPosId)){
                    UserEntity updateUser = new UserEntity();
                    updateUser.setId(user.getId());
                    updateUser.setPositionId(changePositionId);
                    userService.updateById(updateUser);
                }
            }
        }
    }


    /*===================== 权限判断 =======================*/

    @Override
    public Boolean checkBasePermission(String userId, String orgId){
        // 判断用户在某个组织下绑定的角色，是否有基本权限
        List<String> roles = roleService.getAllRoleIdsByUserIdAndOrgId(userId, orgId);
        for (String roleId : roles) {
            if(authorizeService.existByObjId(roleId)){
                return true;
            }
        }
        return false;
    }

    @Override
    public List<ProjectOrganizeRelationEntity> getRelationListByObjectIdAndType(String objectType, String objectId) {
        QueryWrapper<ProjectOrganizeRelationEntity> query = new QueryWrapper<>();
        query.lambda().eq(ProjectOrganizeRelationEntity::getObjectId, objectId);
        query.lambda().eq(ProjectOrganizeRelationEntity::getObjectType, objectType);
        return this.list(query);
    }

}

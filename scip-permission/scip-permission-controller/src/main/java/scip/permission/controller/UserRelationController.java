package scip.permission.controller;

import cn.hutool.core.util.ArrayUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.util.ObjectUtils;
import scip.annotation.UserPermission;
import scip.base.ActionResult;
import scip.constant.MsgCode;
import scip.exception.DataException;
import scip.intercept.IgnoreTenant;
import scip.permission.UserRelationApi;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.RoleEntity;
import scip.permission.entity.UserEntity;
import scip.permission.entity.UserRelationEntity;
import scip.permission.model.permission.PermissionModel;
import scip.permission.model.userrelation.UserRelationForm;
import scip.permission.model.userrelation.UserRelationIdsVO;
import scip.permission.service.RoleService;
import scip.permission.service.UserRelationService;
import scip.permission.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户关系
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Api(tags = "用户关系", value = "UserRelation")
@RestController
@RequestMapping("/UserRelation")
public class UserRelationController implements UserRelationApi {

    @Autowired
    private UserRelationService userRelationService;
    @Autowired
    private UserService userService;
    @Autowired
    private RoleService roleService;

    /**
     * 列表
     *
     * @param objectId 对象主键
     * @return
     */
    @ApiOperation("获取岗位/角色/门户成员列表ids")
    @GetMapping("/{objectId}")
    public ActionResult<UserRelationIdsVO> listTree(@PathVariable("objectId") String objectId) {
        List<UserRelationEntity> data = userRelationService.getListByObjectId(objectId);
        List<String> ids = new ArrayList<>();
        for (UserRelationEntity entity : data) {
            ids.add(entity.getUserId());
        }
        UserRelationIdsVO vo = new UserRelationIdsVO();
        vo.setIds(ids);
        return ActionResult.success(vo);
    }

    /**
     * 保存
     *
     * @param userRelationForm 对象主键
     * @return
     */
    @UserPermission
    @ApiOperation("添加岗位或角色成员")
    @PostMapping("/{objectId}")
    public ActionResult save(@PathVariable("objectId") String objectId, @RequestBody UserRelationForm userRelationForm) {
        List<String> userIds = new ArrayList<>();
        if(userRelationForm.getObjectType().equals(PermissionConst.ROLE)){
            RoleEntity roleEntity = roleService.getById(objectId);
            if(!ObjectUtils.isEmpty(objectId) && !ObjectUtils.isEmpty(roleEntity)){
                if(roleEntity.getEnCode().equals("TENANTADMIN") && userRelationForm.getUserIds().size()==0){
                    throw new DataException("无法删除，必须有一个租户管理员！");
                }
            }
            // 得到禁用的id
            List<UserRelationEntity> listByObjectId = userRelationService.getListByObjectId(objectId, PermissionConst.ROLE);
            List<String> collect = listByObjectId.stream().map(UserRelationEntity::getUserId).collect(Collectors.toList());
            List<String> collect1 = collect.stream().filter(t -> !userRelationForm.getUserIds().contains(t)).collect(Collectors.toList());
            userIds.addAll(collect1);
            Set<String> set = new HashSet<>(userRelationForm.getUserIds());
            set.addAll(userService.getUserList(collect).stream().map(UserEntity::getId).collect(Collectors.toList()));
            List<String> list = new ArrayList<>(set);
            userRelationService.roleSaveByUserIds(objectId, list);
        } else {
            // 得到禁用的id
            List<UserRelationEntity> listByObjectId = userRelationService.getListByObjectId(objectId, PermissionConst.POSITION);
            List<String> collect = listByObjectId.stream().map(UserRelationEntity::getUserId).collect(Collectors.toList());
            List<String> collect1 = collect.stream().filter(t -> !userRelationForm.getUserIds().contains(t)).collect(Collectors.toList());
            userIds.addAll(collect1);
            Set<String> set = new HashSet<>(userRelationForm.getUserIds());
            set.addAll(userService.getUserList(collect).stream().map(UserEntity::getId).collect(Collectors.toList()));
            List<String> list = new ArrayList<>(set);
            userRelationForm.setUserIds(list);
            userRelationService.saveObjectId(objectId,userRelationForm);
        }

        userService.delCurUser(ArrayUtil.toArray(userIds, String.class));
        return ActionResult.success(MsgCode.SU002.get());
    }

    @Override
    @GetMapping("/getList/{userId}")
    public List<UserRelationEntity> getList(@PathVariable("userId") String userId) {
        return userRelationService.getListByUserId(userId);
    }

    @Override
    @GetMapping("/getList")
    public List<UserRelationEntity> getList(@RequestParam("userId") String userId, @RequestParam("objectType") String objectType) {
        return userRelationService.getListByUserId(userId, objectType);
    }

    @Override
    @PostMapping("/getListByUserIdAll")
    public List<UserRelationEntity> getListByUserIdAll(@RequestBody List<String> id) {
        return userRelationService.getListByUserIdAll(id);
    }

    @Override
    @PostMapping("/getListByObjectIdAll")
    public List<UserRelationEntity> getListByObjectIdAll(@RequestBody List<String> id) {
        return userRelationService.getListByObjectIdAll(id);
    }

    @Override
    @GetMapping("/getObjectVoList/{objectType}")
    public List<PermissionModel> getObjectVoList(@PathVariable("objectType")String objectType){
        return userRelationService.getObjectVoList(objectType);
    }

    @Override
    @GetMapping("/getListByObjectTypeId")
    public List<UserRelationEntity> getListByObjectTypeId(@RequestParam("objectId") String objectId, @RequestParam("objectType") String objectType){
        return userRelationService.getListByObjectTypeId(objectId, objectType);
    }

    @Override
    @GetMapping("/getUserListByTenantId")
    @IgnoreTenant
    public List<UserRelationEntity> getUserListByTenantId(@RequestParam("userId") String userId, @RequestParam("tenantId") String tenantId) {
        return userRelationService.getListByUserIdForTenant(userId, tenantId);
    }

    @Override
    @GetMapping("/getObjectListByTenantId")
    @IgnoreTenant
    public List<UserRelationEntity> getObjectListByTenantId(@RequestParam("objectId") String objectId, @RequestParam("objectType") String objectType,
                                                      @RequestParam("tenantId") String tenantId){
        return userRelationService.getObjectListByTenantId(objectId, objectType, tenantId);
    }

}

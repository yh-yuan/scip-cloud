package scip.permission.controller;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.util.ObjectUtils;
import scip.annotation.RolePermission;
import scip.base.ActionResult;
import scip.base.vo.ListVO;
import scip.base.vo.PaginationVO;
import scip.config.ConfigValueUtil;
import scip.constant.MsgCode;
import scip.exception.DataException;
import scip.intercept.IgnoreTenant;
import scip.permission.RoleApi;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.*;
import scip.permission.model.organize.OrganizeModel;
import scip.permission.model.role.*;
import scip.permission.service.*;
import scip.permission.util.PermissionUtil;
import scip.util.*;
import scip.util.data.DataSourceContextHolder;
import scip.util.treeutil.ListToTreeUtil;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.newtreeutil.TreeDotUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 角色管理
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Api(tags = "角色管理", value = "Role")
@RestController
@RequestMapping("/Role")
public class RoleController implements RoleApi {

    @Autowired
    private RoleService roleService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private UserRelationService userRelationService;
    @Autowired
    private OrganizeRelationService organizeRelationService;
    @Autowired
    private OrganizeService organizeService;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private OrganizeAdministratorService organizeAdministratorService;

    /**
     * 获取角色列表
     *
     * @param pagination
     * @return
     */
    @ApiOperation("获取角色列表")
    @GetMapping
    public ActionResult list(RolePagination pagination) {
        // null:全部显示 0：全局
        int globalMark = 1;
//        if("0".equals(pagination.getOrganizeId())){
//            // 显示全局
//            globalMark = 1;
//        }else if("".equals(pagination.getOrganizeId())){
//            // 全部显示
//            globalMark = -1;
//        }
//        else {
//            // 显示组织内
//            globalMark = 0;
//        }
        List<RoleEntity> list = roleService.getList(pagination , globalMark);
        List<RoleListVO> listVO = new ArrayList<>();
        for (RoleEntity entity : list) {
            // 租户下的租户管理员角色不显示在顶级组织下
            if(!ObjectUtils.isEmpty(entity.getEnCode()) && entity.getEnCode().equals("TENANTADMIN") && !ObjectUtils.isEmpty(entity.getTenantId())){
                continue;
            }
            // 角色类型展示
            RoleListVO vo = JsonUtil.getJsonToBean(entity, RoleListVO.class);
            if(entity.getGlobalMark() != null && entity.getGlobalMark().equals(1)){
                vo.setType("全局");
            }else {
                vo.setType("组织");
                QueryWrapper<OrganizeRelationEntity> query = new QueryWrapper<>();
                query.lambda().eq(OrganizeRelationEntity::getObjectType, PermissionConst.ROLE);
                query.lambda().eq(OrganizeRelationEntity::getObjectId, entity.getId());
                List<String> ids = new ArrayList<>();
                for(OrganizeRelationEntity relation : organizeRelationService.list(query)) {
                    ids.add(relation.getOrganizeId());
                }
                String orgInfos = PermissionUtil.getLinkInfoByOrgId(ids, organizeService);
                if(orgInfos.length() > 0){
                    vo.setOrganizeInfo(orgInfos.substring(0, orgInfos.length() -1));
                }else {
                    vo.setOrganizeInfo("");
                }
            }
            listVO.add(vo);
        }
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        return ActionResult.page(listVO,paginationVO);
    }

    /**
     * 角色下拉框列表
     *
     * @return
     */
    @ApiOperation("角色下拉框列表")
    @GetMapping("/Selector")
    public ActionResult<ListVO<RoleSelectorVO>> listAll() {
        List<RoleEntity> list1 = roleService.getList();
        list1 = list1.stream().filter(t -> t != null && t.getEnabledMark() != null && t.getEnabledMark() == 1).collect(Collectors.toList());
        List<OrganizeEntity> list2 = organizeService.getList();
        Map<String, OrganizeModel> organizeModelMap = new HashMap<>();
        Map<String, OrganizeEntity> organizeEntityMap = new HashMap<>();
        List<OrganizeModel> organizeList = JsonUtil.getJsonToList(list2, OrganizeModel.class);
        for(OrganizeModel organizeModel : organizeList) {
            organizeModelMap.put(organizeModel.getId(), organizeModel);
        }
        for(OrganizeEntity organizeEntity : list2) {
            organizeEntityMap.put(organizeEntity.getId(), organizeEntity);
        }
        List<RoleModel> roleModels = new ArrayList<>();
        List<RoleSelectorVO> modelList = new ArrayList<>();

        // 全局展示
        RoleSelectorVO globalParent = new RoleSelectorVO();
        String globalParentId = "1";
        globalParent.setFullName("全局");
        globalParent.setId("1");
        globalParent.setId(globalParentId);
        globalParent.setOnlyId("organizeList_0");
        globalParent.setIcon("icon-jk icon-jk-global-role");
        List<RoleSelectorVO> globalModelList = JsonUtil.getJsonToList(roleService.getGlobalList(), RoleSelectorVO.class);
        globalModelList.forEach(g-> {
            g.setType("role");
            g.setOnlyId(UUID.randomUUID().toString());
            g.setParentId(globalParentId);
            g.setIcon("icon-jk icon-jk-generator-role");
        });
        globalParent.setHasChildren(globalModelList.size() > 0);
        globalParent.setChildren(globalModelList);
        globalParent.setIsLeaf(false);
        globalParent.setIcon("icon-jk icon-jk-global-role");
        modelList.add(globalParent);
        for (RoleEntity roleEntity : list1) {
            if (roleEntity.getEnabledMark() == 0) {
                continue;
            }
            List<OrganizeRelationEntity> relationListByObjectIdAndType = organizeRelationService.getRelationListByObjectIdAndType(PermissionConst.ROLE, roleEntity.getId());
            for (OrganizeRelationEntity entity : relationListByObjectIdAndType) {
                RoleModel roleVo = JsonUtil.getJsonToBean(roleEntity, RoleModel.class);
                // 必须加这个标识，不然前端会报错
                roleVo.setType("role");
                roleVo.setOnlyId(UUID.randomUUID().toString());
                String organizeId = entity.getOrganizeId();
                roleVo.setParentId(organizeId);
                roleVo.setIcon("icon-jk icon-jk-generator-role");
                OrganizeEntity organizeEntity = organizeEntityMap.getOrDefault(organizeId, null);
                if (organizeEntity != null) {
                    roleVo.setOrganize(organizeService.getFullNameByOrgIdTree(organizeEntity.getOrganizeIdTree(), "/", organizeModelMap));
                    roleVo.setOrganizeIds(organizeService.getOrgIdTree(organizeEntity));
                } else {
                    roleVo.setOrganizeIds(new ArrayList<>());
                }
                roleModels.add(roleVo);
            }
        }
        List<RoleModel> orgList = new ArrayList<>(16);
        list2.stream().forEach(org -> {
            RoleModel orgVo = JsonUtil.getJsonToBean(org, RoleModel.class);
            orgVo.setType(org.getCategory());
            orgVo.setIcon(StringUtil.isNotEmpty(org.getCategory()) ? "company".equals(org.getCategory()) ? "icon-jk icon-jk-tree-organization3" : "icon-jk icon-jk-tree-department1" : "");
            orgVo.setOnlyId(UUID.randomUUID().toString());
            if(ObjectUtils.isEmpty(orgVo.getSortCode())){
                orgVo.setSortCode(0L);
            }
            OrganizeEntity organizeEntity = organizeEntityMap.getOrDefault(orgVo.getId(), null);
            if (organizeEntity != null) {
                orgVo.setOrganize(organizeService.getFullNameByOrgIdTree(organizeEntity.getOrganizeIdTree(), "/",organizeModelMap));
                orgVo.setOrganizeIds(organizeService.getOrgIdTree(organizeEntity));
            } else {
                orgVo.setOrganizeIds(new ArrayList<>());
            }
            orgList.add(orgVo);
        });
        JSONArray objects = ListToTreeUtil.treeWhere(roleModels, orgList);
        List<RoleModel> jsonToList = JsonUtil.getJsonToList(objects, RoleModel.class);

        List<RoleModel> list = new ArrayList<>(16);
        // 得到角色的值
        List<RoleModel> collect = jsonToList.stream().filter(t -> "role".equals(t.getType())).sorted(Comparator.comparing(RoleModel::getSortCode)).collect(Collectors.toList());
        list.addAll(collect);
        jsonToList.removeAll(collect);
        List<RoleModel> collect1 = jsonToList.stream().sorted(Comparator.comparing(RoleModel::getSortCode).thenComparing(RoleModel::getCreatorTime, Comparator.reverseOrder())).collect(Collectors.toList());
        list.addAll(collect1);

        List<SumTree<RoleModel>> trees = TreeDotUtils.convertListToTreeDot(list);
        modelList.addAll(JsonUtil.getJsonToList(trees, RoleSelectorVO.class));

        ListVO vo = new ListVO();
        vo.setList(modelList);
        return ActionResult.success(vo);
    }

    /**
     * 分级管理下角色下拉框列表
     *
     * @return
     */
    @ApiOperation("分级管理下角色下拉框列表")
    @GetMapping("/SelectorByPermission")
    public ActionResult<ListVO<RoleSelectorVO>> roleListAll() {
        boolean isAdministrator = userProvider.get().getIsAdministrator();
        List<RoleEntity> list1 = new ArrayList<>(16);
        List<OrganizeEntity> list2 = organizeService.getList();

        Map<String, OrganizeModel> organizeModelMap = new HashMap<>();
        Map<String, OrganizeEntity> organizeEntityMap = new HashMap<>();
        List<OrganizeModel> organizeList = JsonUtil.getJsonToList(list2, OrganizeModel.class);
        for(OrganizeModel organizeModel : organizeList) {
            organizeModelMap.put(organizeModel.getId(), organizeModel);
        }
        for(OrganizeEntity organizeEntity : list2) {
            organizeEntityMap.put(organizeEntity.getId(), organizeEntity);
        }

        List<RoleModel> roleModels = new ArrayList<>();
        List<RoleSelectorVO> modelList = new ArrayList<>();

        if (!isAdministrator) {
            Set<String> set = new HashSet<>(16);
            // 获取用户分级管理的权限
            List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdministratorService.getOrganizeAdministratorEntity(UserProvider.getLoginUserId());
            organizeAdministratorEntity.stream().forEach(t->{
                // 如果有本层编辑权限
                if ("1".equals(String.valueOf(t.getThisLayerEdit()))) {
                    set.add(t.getOrganizeId());
                }
                if ("1".equals(String.valueOf(t.getSubLayerEdit()))) {
                    // 如果有子层编辑权限
                    List<String> underOrganizations = organizeService.getUnderOrganizations(t.getOrganizeId());
                    set.addAll(underOrganizations);
                }
            });
            List<OrganizeEntity> finalOrganizeEntities = new ArrayList<>(16);
            set.forEach(t->{
                OrganizeEntity entity = organizeEntityMap.getOrDefault(t, null);
                if (entity != null) {
                    finalOrganizeEntities.add(entity);
                }
            });
            List<OrganizeRelationEntity> relationListByOrganizeId = organizeRelationService.getRelationListByOrganizeId(finalOrganizeEntities.stream().map(OrganizeEntity::getId).collect(Collectors.toList()));
            list1 = roleService.getListByIds(relationListByOrganizeId.stream().filter(t->PermissionConst.ROLE.equals(t.getObjectType())).map(OrganizeRelationEntity::getObjectId).collect(Collectors.toList()));
        } else {
            list1 = roleService.getList();
        }
        list1 = list1.stream().filter(t -> t != null && t.getEnabledMark() != null && t.getEnabledMark() == 1).collect(Collectors.toList());
        for (RoleEntity roleEntity : list1) {
            List<OrganizeRelationEntity> relationListByObjectIdAndType = organizeRelationService.getRelationListByObjectIdAndType(PermissionConst.ROLE, roleEntity.getId());
            for (OrganizeRelationEntity entity : relationListByObjectIdAndType) {
                RoleModel roleVo = JsonUtil.getJsonToBean(roleEntity, RoleModel.class);
                // 必须加这个标识，不然前端会报错
                roleVo.setType("role");
                roleVo.setOnlyId(UUID.randomUUID().toString());
                roleVo.setParentId(entity.getOrganizeId());
                roleModels.add(roleVo);
            }
        }
        List<RoleModel> orgList = new ArrayList<>(16);
        list2.stream().forEach(org -> {
            RoleModel orgVo = JsonUtil.getJsonToBean(org, RoleModel.class);
            orgVo.setType(org.getCategory());
            orgVo.setIcon(StringUtil.isNotEmpty(org.getCategory()) ? "company".equals(org.getCategory()) ? "icon-jk icon-jk-tree-organization3" : "icon-jk icon-jk-tree-department1" : "");
            orgVo.setOnlyId(UUID.randomUUID().toString());
            orgVo.setSortCode(ObjectUtils.isEmpty(org.getSortCode())?0:org.getSortCode());
            orgList.add(orgVo);
        });
        JSONArray objects = ListToTreeUtil.treeWhere(roleModels, orgList);
        List<RoleModel> jsonToList = JsonUtil.getJsonToList(objects, RoleModel.class);

        List<RoleModel> list = new ArrayList<>(16);
        // 得到角色的值
        List<RoleModel> collect = jsonToList.stream().filter(t -> "role".equals(t.getType())).sorted(Comparator.comparing(RoleModel::getSortCode)).collect(Collectors.toList());
        list.addAll(collect);
        jsonToList.removeAll(collect);
        List<RoleModel> collect1 = jsonToList.stream().sorted(Comparator.comparing(RoleModel::getSortCode).thenComparing(RoleModel::getCreatorTime, Comparator.reverseOrder())).collect(Collectors.toList());
        list.addAll(collect1);

        List<SumTree<RoleModel>> trees = TreeDotUtils.convertListToTreeDot(list);
//        trees.removeAll(trees.stream().filter(t->!"-1".equals(t.getParentId())).collect(Collectors.toList()));
        modelList.addAll(JsonUtil.getJsonToList(trees, RoleSelectorVO.class));

        // 如果是管理员需要展示全局角色
        if (isAdministrator) {
            // 全局展示
            RoleSelectorVO globalParent = new RoleSelectorVO();
            String globalParentId = "1";
            globalParent.setFullName("全局");
            globalParent.setId("1");
            globalParent.setId(globalParentId);
            globalParent.setOnlyId("organizeList_0");
            List<RoleSelectorVO> globalModelList = JsonUtil.getJsonToList(roleService.getGlobalList(), RoleSelectorVO.class);
            globalModelList.forEach(g-> {
                g.setType("role");
                g.setOnlyId(UUID.randomUUID().toString());
                g.setParentId(globalParentId);
            });
            globalParent.setHasChildren(globalModelList.size() > 0);
            globalParent.setChildren(globalModelList);
            globalParent.setIsLeaf(false);
            globalParent.setIcon("icon-jk icon-jk-global-role");
            modelList.add(globalParent);
        }
        ListVO vo = new ListVO();
        vo.setList(modelList);
        return ActionResult.success(vo);
    }

    /**
     * 获取角色信息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取角色信息")
    @GetMapping("/{id}")
    public ActionResult<RoleInfoVO> getInfo(@PathVariable("id") String id) throws DataException {
        RoleEntity entity = roleService.getInfo(id);
        RoleInfoVO vo = JsonUtilEx.getJsonToBeanEx(entity, RoleInfoVO.class);
        // 通过组织角色关联表获取组织
        QueryWrapper<OrganizeRelationEntity> query = new QueryWrapper<>();
        query.lambda().eq(OrganizeRelationEntity::getObjectType, PermissionConst.ROLE);
        query.lambda().eq(OrganizeRelationEntity::getObjectId, id);

        List<String> ids = new ArrayList<>();
        organizeRelationService.list(query).forEach(relation->{
            ids.add(relation.getOrganizeId());
        });
        vo.setOrganizeIdsTree(PermissionUtil.getOrgIdsTree(ids, 1, organizeService));
        return ActionResult.success(vo);
    }



    /**
     * 新建角色
     *
     * @param roleCrForm
     * @return
     */
    @RolePermission
    @ApiOperation("新建角色")
    @PostMapping
    @Transactional
    public ActionResult<String> create(@RequestBody @Valid RoleCrForm roleCrForm) {
        RoleEntity entity = JsonUtil.getJsonToBean(roleCrForm, RoleEntity.class);
        if (roleService.isExistByFullName(roleCrForm.getFullName(), entity.getId(), roleCrForm.getGlobalMark())) {
            return ActionResult.fail("角色名称不能重复");
        }
        if (roleService.isExistByEnCode(roleCrForm.getEnCode(), entity.getId())) {
            return ActionResult.fail("角色编码不能重复");
        }

        // 角色的类型是啥，放organizeId，全局角色设置
        String roleId = RandomUtil.uuId();
        entity.setId(roleId);
        createOrganizeRoleRelation(roleCrForm.getOrganizeIdsTree(), roleId, roleCrForm.getGlobalMark());
        roleService.create(entity);
        return ActionResult.success(MsgCode.SU001.get());
    }

    /**
     * 更新角色
     *
     * @param id         主键值
     * @param roleUpForm
     * @return
     */
    @RolePermission
    @ApiOperation("更新角色")
    @PostMapping("/Update/{id}")
    @Transactional
    public ActionResult<String> update(@RequestBody @Valid RoleUpForm roleUpForm, @PathVariable("id") String id) throws DataException {
        // 如果角色下面有用户则不允许修改角色类型和所属组织
        RoleEntity entity0 = roleService.getInfo(id);
        // 组织关系
        List<OrganizeRelationEntity> relationListByRoleId = organizeRelationService.getRelationListByRoleId(id);
        // 得到组织id
        if (entity0 != null) {
            List<UserRelationEntity> bingUserByRoleList = userRelationService.getListByObjectId(id, PermissionConst.ROLE);
            if (bingUserByRoleList.size() > 0) {
                // 修改角色类型
                if (!entity0.getGlobalMark().equals(roleUpForm.getGlobalMark())) {
                    return ActionResult.fail(MsgCode.FA023.get());
                }
                // 如果是修改状态的话
                if (!entity0.getEnabledMark().equals(roleUpForm.getEnabledMark())) {
                    return ActionResult.fail("更新失败！已绑定用户，无法修改状态");
                }

            }
        }

        if (roleUpForm.getGlobalMark() != 1) {
            List<String> beforeOrgIds = relationListByRoleId.stream().map(OrganizeRelationEntity::getOrganizeId).collect(Collectors.toList());
            List<String> updateOrgIds = PermissionUtil.getOrgIdsByFormTree(organizeService, roleUpForm.getOrganizeIdsTree());
            // 并集：所有未修改的ID
            List<String> unUpdateOrgIds = beforeOrgIds.stream().filter(updateOrgIds::contains).collect(Collectors.toList());
            // 差集：减少的ID
            beforeOrgIds.removeAll(unUpdateOrgIds);

            // 当角色绑定用户不让其更改角色所属组织
            String info = roleService.getBindInfo(id, beforeOrgIds);
            if(info != null){
                return ActionResult.fail(MsgCode.FA023.get());
            }
        }

        RoleEntity entity = JsonUtil.getJsonToBean(roleUpForm, RoleEntity.class);
        if (roleService.isExistByFullName(roleUpForm.getFullName(), id, roleUpForm.getGlobalMark())) {
            return ActionResult.fail("角色名称不能重复");
        }
        if (roleService.isExistByEnCode(roleUpForm.getEnCode(), id)) {
            return ActionResult.fail("角色编码不能重复");
        }
        boolean flag = roleService.update(id, entity);
        if (!flag) {
            return ActionResult.fail(MsgCode.FA002.get());
        }
        createOrganizeRoleRelation(roleUpForm.getOrganizeIdsTree(), id, roleUpForm.getGlobalMark());
        return ActionResult.success(MsgCode.SU004.get());
    }

    /**
     * 添加组织角色关联关系
     */
    private Boolean createOrganizeRoleRelation(List<List<String>> organizeIdsTree, String roleId, Integer globalMark) {
        // 清除之前的关联关系
        QueryWrapper<OrganizeRelationEntity> query = new QueryWrapper<>();
        query.lambda().eq(OrganizeRelationEntity::getObjectType, PermissionConst.ROLE);
        query.lambda().eq(OrganizeRelationEntity::getObjectId, roleId);
        organizeRelationService.remove(query);
        // globalMark等于0时，为组织角色
        if(globalMark.equals(0)) {
            List<OrganizeRelationEntity> relationList = new ArrayList<>();
            for (List<String> organizeIds : organizeIdsTree) {
                // 组织id数组树最后一个数组最后一个id，是需要储存的id
                String organizeId = organizeIds.get(organizeIds.size() - 1);
                // 添加与组织的关联关系
                OrganizeRelationEntity organizeRelationEntity = new OrganizeRelationEntity();
                organizeRelationEntity.setId(RandomUtil.uuId());
                organizeRelationEntity.setOrganizeId(organizeId);
                organizeRelationEntity.setObjectType(PermissionConst.ROLE);
                organizeRelationEntity.setObjectId(roleId);
                relationList.add(organizeRelationEntity);
            }
            organizeRelationService.saveBatch(relationList);
        }
        return true;
    }

    /**
     * 删除角色
     *
     * @param id 主键值
     * @return
     */
    @RolePermission
    @ApiOperation("删除角色")
    @GetMapping("/Delete/{id}")
    public ActionResult<String> delete(@PathVariable("id") String id) {
        // 当角色绑定用户不让其删除
        if(userRelationService.existByObj(PermissionConst.ROLE, id)){
            return ActionResult.fail(MsgCode.FA024.get());
        }
        RoleEntity entity = roleService.getInfo(id);
        if (entity != null) {
            List<UserRelationEntity> userRelList = userRelationService.getListByObjectId(id);
            if (userRelList.size() > 0) {
                return ActionResult.fail("该角色下有数据权限");
            }
            for (UserRelationEntity entity1 : userRelList) {
                UserEntity entity2 = userService.getById(entity1.getUserId());
                if (entity2 != null) {
                    String newRoleId = entity2.getRoleId().replace(id, "");
                    if (entity2.getRoleId().contains(id)) {
                        if (newRoleId.length() != 0 && newRoleId.substring(0, 1) == ",") {
                            entity2.setRoleId(newRoleId.substring(1));
                        } else if (newRoleId.length() != 0) {
                            entity2.setRoleId(newRoleId.replace(",,", ","));
                        }
                    }
                }
            }
            // 删除所有用户角色关联
            userRelationService.deleteAllByObjId(id);
            // 删除所有组织角色关联
            organizeRelationService.deleteAllByRoleId(id);
            roleService.delete(entity);
            return ActionResult.success(MsgCode.SU003.get());
        }
        return ActionResult.fail(MsgCode.FA003.get());
    }

    /**
     * 更新角色状态
     *
     * @param id 主键值
     * @return
     */
    @RolePermission
    @ApiOperation("更新角色状态")
    @PostMapping("/{id}/Actions/State")
    public ActionResult<String> disable(@PathVariable("id") String id) {
        RoleEntity entity = roleService.getInfo(id);
        if (entity != null) {
            if ("1".equals(String.valueOf(entity.getEnabledMark()))) {
                entity.setEnabledMark(0);
            } else {
                entity.setEnabledMark(1);
            }
            roleService.update(id, entity);
            return ActionResult.success(MsgCode.SU005.get());
        }
        return ActionResult.fail(MsgCode.FA007.get());
    }

    /**
     * 通过组织id获取岗位列表
     *
     * @param organizeIds 组织id数组
     * @return 角色列表
     */
    @ApiOperation("获取角色列表通过组织id数组")
    @PostMapping("/getListByOrgIds")
    public ActionResult<ListVO<RoleModel>> getListByOrganizeIds(@RequestBody @Valid Map<String,List<String>> organizeIds) {
        List<RoleModel> modelAll = new ArrayList<>();

        for(String organizeId : organizeIds.get("organizeIds")){
            OrganizeEntity organizeEntity = organizeService.getInfo(organizeId);
            if(organizeEntity != null){
                RoleModel organizeModel = JsonUtil.getJsonToBean(organizeEntity, RoleModel.class);
                List<OrganizeRelationEntity> roleRelations = organizeRelationService.getListByTypeAndOrgId(PermissionConst.ROLE, organizeId);
                List<SumTree<RoleModel>> roleList = new ArrayList<>();
                for(OrganizeRelationEntity roleRelation : roleRelations){
                    RoleEntity roleEntity = roleService.getInfo(roleRelation.getObjectId());
                    // 非全局
                    if(roleEntity.getGlobalMark() == 0){
                        RoleModel roleModel = JsonUtil.getJsonToBean(roleService.getInfo(roleRelation.getObjectId()), RoleModel.class);
                        roleModel.setHasChildren(false);
                        roleList.add(roleModel);
                    }
                }
                organizeModel.setHasChildren(true);
                organizeModel.setChildren(roleList);
                modelAll.add(organizeModel);
            }
        }

        // 获取全局角色
        List<SumTree<RoleModel>> models = new ArrayList<>();
        roleService.getGlobalList().forEach(r->{
            models.add(JsonUtil.getJsonToBean(r, RoleModel.class));
        });
        RoleModel modelGlobal = new RoleModel();
        modelGlobal.setFullName("全局");
        modelGlobal.setHasChildren(true);
        modelGlobal.setId("0");
        modelGlobal.setChildren(models);
        modelAll.add(modelGlobal);

        ListVO<RoleModel> vo = new ListVO<>();
        vo.setList(modelAll);
        return ActionResult.success(vo);
    }

    @Override
    @PostMapping("/getListByUserId")
    @NoDataSourceBind
    @IgnoreTenant
    public List<RoleEntity> getListByUserId(@RequestBody RoleInfoModel roleInfoModel) {
        //判断是否为多租户
        if (configValueUtil.isMultiTenancy()) {
            DataSourceContextHolder.setDatasource(roleInfoModel.getTenantId(), roleInfoModel.getDbName(), roleInfoModel.isAssignDataSource());
        }
        return roleService.getListByUserId(roleInfoModel.getId());
    }

    @Override
    @GetMapping("/getInfoById/{id}")
    public RoleEntity getInfoById(@PathVariable("id") String id) {
        return roleService.getInfo(id);
    }

    @Override
    @GetMapping("/getRoleIdsByCurrentUser")
    public List<String> getRoleIdsByCurrentUser() {
        return roleService.getRoleIdsByCurrentUser();
    }

    @Override
    @PostMapping("/getListByIds")
    public List<RoleEntity> getListByIds(@RequestBody List<String> roleIds) {
        return roleService.getListByIds(roleIds);
    }

    @Override
    @GetMapping("/getAllRoleIdsByUserIdAndOrgId")
    public List<String> getAllRoleIdsByUserIdAndOrgId(@RequestParam("userId")String userId, @RequestParam("orgId")String orgId) {
        return roleService.getAllRoleIdsByUserIdAndOrgId(userId,orgId);
    }

    @Override
    @GetMapping("/getListAll")
    public List<RoleEntity> getListAll() {
        return roleService.getList();
    }

    @Override
    @GetMapping("/getRoleMap")
    public Map<String, Object> getRoleMap(@RequestParam ("type")String type) {
        if ("id-fullName".equals(type)){
            return roleService.getRoleMap();
        } else {
            return roleService.getRoleNameAndIdMap();
        }
    }

    @Override
    @PostMapping("/getListByOrgIds/{tenantId}")
    public ListVO<RoleModel> getListByOrganizeIds(@PathVariable("tenantId") String tenantId, @Valid Map<String, List<String>> organizeIds) {
        List<RoleModel> modelAll = new ArrayList<>();

        for(String organizeId : organizeIds.get("organizeIds")){
            OrganizeEntity organizeEntity = organizeService.getInfo(organizeId,tenantId);
            if(organizeEntity != null){
                RoleModel organizeModel = JsonUtil.getJsonToBean(organizeEntity, RoleModel.class);
                List<OrganizeRelationEntity> roleRelations = organizeRelationService.getListByTypeAndOrgIdAndTenantId(PermissionConst.ROLE, organizeId,tenantId);
                List<SumTree<RoleModel>> roleList = new ArrayList<>();
                for(OrganizeRelationEntity roleRelation : roleRelations){
                    RoleEntity roleEntity = roleService.getInfo(roleRelation.getObjectId(),tenantId);
                    // 非全局
                    if(roleEntity.getGlobalMark() == 0){
                        RoleModel roleModel = JsonUtil.getJsonToBean(roleService.getInfo(roleRelation.getObjectId(),tenantId), RoleModel.class);
                        roleModel.setHasChildren(false);
                        roleList.add(roleModel);
                    }
                }
                organizeModel.setHasChildren(true);
                organizeModel.setChildren(roleList);
                modelAll.add(organizeModel);
            }
        }

        // 获取全局角色
        List<SumTree<RoleModel>> models = new ArrayList<>();
        roleService.getGlobalList(tenantId).forEach(r->{
            models.add(JsonUtil.getJsonToBean(r, RoleModel.class));
        });
        RoleModel modelGlobal = new RoleModel();
        modelGlobal.setFullName("全局");
        modelGlobal.setHasChildren(true);
        modelGlobal.setId("0");
        modelGlobal.setChildren(models);
        modelAll.add(modelGlobal);

        ListVO<RoleModel> vo = new ListVO<>();
        vo.setList(modelAll);
        return vo;
    }
}

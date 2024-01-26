package scip.controller;

import cn.scip.spring.file.storage.FileInfo;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Cleanup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import scip.annotation.UserPermission;
import scip.base.ActionResult;
import scip.base.DictionaryDataApi;
import scip.base.Page;
import scip.base.SynThirdInfoApi;
import scip.base.UserInfo;
import scip.base.entity.DictionaryDataEntity;
import scip.base.entity.DictionaryTypeEntity;
import scip.base.model.dictionarydata.DictionaryDataAllModel;
import scip.base.model.dictionarydata.DictionaryDataAllVO;
import scip.base.service.DictionaryDataService;
import scip.base.service.DictionaryTypeService;
import scip.base.vo.DownloadVO;
import scip.base.vo.ListVO;
import scip.base.vo.PageListVO;
import scip.base.vo.PaginationVO;
import scip.config.ConfigValueUtil;
import scip.constant.FileTypeConstant;
import scip.constant.MsgCode;
import scip.exception.DataException;
import scip.exception.ImportException;
import scip.file.FileApi;
import scip.file.FileUploadApi;
import scip.permission.GroupApi;
import scip.permission.OrganizeApi;
import scip.permission.RoleApi;
import scip.permission.UserApi;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.GroupEntity;
import scip.permission.entity.OrganizeAdministratorEntity;
import scip.permission.entity.OrganizeEntity;
import scip.permission.entity.OrganizeRelationEntity;
import scip.permission.entity.PositionEntity;
import scip.permission.entity.RoleEntity;
import scip.permission.entity.SocialsUserEntity;
import scip.permission.entity.UserEntity;
import scip.permission.entity.UserRelationEntity;
import scip.permission.model.SynThirdQyModel;
import scip.permission.model.SysThirdDeleteModel;
import scip.permission.model.organize.OrganizeByAuthModel;
import scip.permission.model.organize.OrganizeDepartSelectorListVO;
import scip.permission.model.organize.OrganizeModel;
import scip.permission.model.organize.OrganizeSelectorByAuthVO;
import scip.permission.model.permission.PermissionModel;
import scip.permission.model.role.RoleModel;
import scip.permission.model.socails.SocialsUserModel;
import scip.permission.model.socails.SocialsUserVo;
import scip.permission.model.user.PaginationUser;
import scip.permission.model.user.UserByRoleVO;
import scip.permission.model.user.UserCrForm;
import scip.permission.model.user.UserExportVO;
import scip.permission.model.user.UserImportVO;
import scip.permission.model.user.UserInfoVO;
import scip.permission.model.user.UserListVO;
import scip.permission.model.user.UserResetPasswordForm;
import scip.permission.model.user.UserUpForm;
import scip.permission.model.usergroup.GroupSelectorVO;
import scip.permission.model.usergroup.GroupTreeModel;
import scip.permission.rest.PullUserUtil;
import scip.permission.service.GroupService;
import scip.permission.service.OrganizeAdministratorService;
import scip.permission.service.OrganizeRelationService;
import scip.permission.service.OrganizeService;
import scip.permission.service.PositionService;
import scip.permission.service.RoleService;
import scip.permission.service.SocialsUserService;
import scip.permission.service.UserRelationService;
import scip.permission.service.UserService;
import scip.permission.util.PermissionUtil;
import scip.permission.util.socials.SocialsAuthEnum;
import scip.permission.util.socials.SocialsConfig;
import scip.util.CacheKeyUtil;
import scip.util.ExcelUtil;
import scip.util.JsonUtil;
import scip.util.JsonUtilEx;
import scip.util.Md5Util;
import scip.util.RandomUtil;
import scip.util.RedisUtil;
import scip.util.StringUtil;
import scip.util.UpUtil;
import scip.util.UploaderUtil;
import scip.util.UserProvider;
import scip.util.enums.DictionaryDataEnum;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.newtreeutil.TreeDotUtils;
import scip.util.wxutil.HttpUtil;

import javax.validation.Valid;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

/**
 * @author jky
 * @date 2024-01-16 14:26
 */
@Api(tags = "租户用户管理", value = "TenantUser")
@RestController
@Slf4j
@RequestMapping("/TenantUser")
public class TenantUserController {

    @Autowired
    private GroupService userGroupService;
    @Autowired
    private CacheKeyUtil cacheKeyUtil;
    /**
     * 取出线程池
     */
    @Autowired
    private Executor threadPoolExecutor;
    @Autowired
    private SynThirdInfoApi synThirdInfoApi;
    @Autowired
    private GroupApi groupApi;
    @Autowired
    private RoleApi roleApi;
    @Autowired
    private FileApi fileApi;
    @Autowired
    private OrganizeApi organizeApi;
    @Autowired
    private UserApi userApi;
    @Autowired
    private FileUploadApi fileUploadApi;

    @Autowired
    private DictionaryDataApi dictionaryDataApi;

    @Autowired
    private OrganizeService organizeService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private OrganizeAdministratorService organizeAdministratorService;
    @Autowired
    private PositionService positionService;
    @Autowired
    private UserRelationService userRelationService;
    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private SocialsUserService socialsUserService;
    @Autowired
    private SocialsConfig socialsConfig;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private DictionaryTypeService dictionaryTypeService;
    @Autowired
    private DictionaryDataService dictionaryDataService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private OrganizeRelationService organizeRelationService;


    /**
     * 获取分组管理下拉框
     *
     * @param tenantId
     * @return
     */
    @ApiOperation("获取分组管理下拉框")
    @GetMapping("/Group/Selector")
    public ActionResult<List<GroupSelectorVO>> selector(@RequestParam("tenantId") String tenantId) {
//        List<GroupSelectorVO> selector = groupApi.selector(tenantId);

        List<GroupTreeModel> tree = new ArrayList<>();
        List<GroupSelectorVO> list=new ArrayList<>();
        List<GroupEntity> data = userGroupService.listForTenant(tenantId);
        List<DictionaryDataEntity> dataEntityList = dictionaryDataApi.getListByTypeDataCodeForTenant(DictionaryDataEnum.PERMISSION_GROUP.getDictionaryTypeId(),tenantId);
        // 获取分组管理外层菜单
        if(data!=null&&dataEntityList!=null){
            for (DictionaryDataEntity dictionaryDataEntity : dataEntityList) {
                GroupTreeModel firstModel = JsonUtil.getJsonToBean(dictionaryDataEntity, GroupTreeModel.class);
                firstModel.setId(dictionaryDataEntity.getId());
                firstModel.setType("0");
                long num = data.stream().filter(t -> t.getType().equals(dictionaryDataEntity.getId())).count();
                firstModel.setNum(num);
                if (num > 0) {
                    tree.add(firstModel);
                }
            }
            for (GroupEntity entity : data) {
                GroupTreeModel treeModel = JsonUtil.getJsonToBean(entity, GroupTreeModel.class);
                treeModel.setType("group");
                treeModel.setParentId(entity.getType());
                treeModel.setIcon("icon-jk icon-jk-generator-group1");
                treeModel.setId(entity.getId());
                DictionaryDataEntity dataEntity = dictionaryDataApi.getInfo(entity.getType(),tenantId);
                if (dataEntity != null) {
                    tree.add(treeModel);
                }
            }
            List<SumTree<GroupTreeModel>> sumTrees = TreeDotUtils.convertListToTreeDot(tree);
            list = JsonUtil.getJsonToList(sumTrees, GroupSelectorVO.class);
            ListVO<GroupSelectorVO> vo = new ListVO<>();
            vo.setList(list);
        }
        return ActionResult.success(list);
    }

    @ApiOperation("获取部门下拉框")
    @GetMapping("/Organize/Department/Selector/{id}/{tenantId}")
    public ActionResult<ListVO<OrganizeDepartSelectorListVO>> getListDepartment(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId) {

//        ListVO<OrganizeDepartSelectorListVO> listDepartmentForTenant = organizeApi.getListDepartmentForTenant(id, tenantId);
        List<OrganizeEntity> allList = organizeService.getListForTenant(tenantId);
        if (!"0".equals(id)) {
            allList.remove(organizeService.getInfo(id,tenantId));
        }
        List<OrganizeEntity> data = allList.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
        List<OrganizeModel> models = JsonUtil.getJsonToList(data, OrganizeModel.class);
        for (OrganizeModel model : models) {
            if ("department".equals(model.getType())) {
                model.setIcon("icon-jk icon-jk-tree-department1");
            } else if ("company".equals(model.getType())) {
                model.setIcon("icon-jk icon-jk-tree-organization3");
            }
        }

        models.forEach(t -> {
            t.setOrganize(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/",tenantId));
            if (StringUtil.isNotEmpty(t.getOrganizeIdTree())) {
                String[] split = t.getOrganizeIdTree().split(",");
                if (split.length > 0) {
                    t.setOrganizeIds(Arrays.asList(split));
                } else {
                    t.setOrganizeIds(new ArrayList<>());
                }
            }
        });

        List<SumTree<OrganizeModel>> trees = TreeDotUtils.convertListToTreeDotFilter(models);
        List<OrganizeDepartSelectorListVO> listVO = JsonUtil.getJsonToList(trees, OrganizeDepartSelectorListVO.class);
        ListVO vo = new ListVO();
        vo.setList(listVO);
        return ActionResult.success(vo);
    }

    /**
     * 获取数据字典列表
     *
     * @param tenantId
     * @return
     */
    @ApiOperation("获取数据字典列表(分类+内容)")
    @GetMapping("/DictionaryData/All")
    public ActionResult allBindDictionary(@RequestParam("tenantId") String tenantId) {
//        ListVO<Map<String, Object>> mapListVO = dictionaryDataApi.allBindDictionary(tenantId);
        List<DictionaryTypeEntity> dictionaryTypeList = dictionaryTypeService.getList(tenantId);
        List<Map<String, Object>> list = new ArrayList<>();
        for (DictionaryTypeEntity dictionaryTypeEntity : dictionaryTypeList) {
            List<DictionaryDataEntity> childNodeList = dictionaryDataService.getList(dictionaryTypeEntity.getId(), true,tenantId);
            if (dictionaryTypeEntity.getIsTree() != null && dictionaryTypeEntity.getIsTree().compareTo(1) == 0) {
                List<Map<String, Object>> selectList = new ArrayList<>();
                for (DictionaryDataEntity item : childNodeList) {
                    Map<String, Object> ht = new HashMap<>();
                    ht.put("fullName", item.getFullName());
                    ht.put("enCode", item.getEnCode()==null?"":item.getEnCode());
                    ht.put("id", item.getId());
                    ht.put("parentId", item.getParentId());
                    selectList.add(ht);
                }
                //==============转换树
                List<SumTree<DictionaryDataAllModel>> list1 = scip.util.treeutil.TreeDotUtils.convertListToTreeDot(JsonUtil.getJsonToList(selectList, DictionaryDataAllModel.class));
                List<DictionaryDataAllVO> list2 = JsonUtil.getJsonToList(list1, DictionaryDataAllVO.class);
                //==============
                Map<String, Object> ht_item = new HashMap<>();
                ht_item.put("id", dictionaryTypeEntity.getId());
                ht_item.put("enCode", dictionaryTypeEntity.getEnCode());
                ht_item.put("dictionaryList", list2);
                ht_item.put("isTree", 1);
                list.add(ht_item);
            } else {
                List<Map<String, Object>> selectList = new ArrayList<>();
                for (DictionaryDataEntity item : childNodeList) {
                    Map<String, Object> ht = new HashMap<>();
                    ht.put("enCode", item.getEnCode());
                    ht.put("id", item.getId());
                    ht.put("fullName", item.getFullName());
                    selectList.add(ht);
                }
                Map<String, Object> ht_item = new HashMap<>();
                ht_item.put("id", dictionaryTypeEntity.getId());
                ht_item.put("enCode", dictionaryTypeEntity.getEnCode());
                ht_item.put("dictionaryList", selectList);
                ht_item.put("isTree", 0);
                list.add(ht_item);
            }
        }
        ListVO<Map<String, Object>> vo = new ListVO<>();
        vo.setList(list);
        return ActionResult.success(vo);
    }

    /**
     * 获取组织下拉框列表
     *
     * @return
     */
    @ApiOperation("获取组织下拉框列表")
    @GetMapping("/Department/SelectorByAuth/{id}")
    public ActionResult<ListVO<OrganizeSelectorByAuthVO>> getDepartmentSelectorByAuth(@PathVariable("id") String id, @RequestParam("tenantId") String tenantId) {

//        ListVO<OrganizeSelectorByAuthVO> departmentSelectorByAuth = organizeApi.getDepartmentSelectorByAuth(id, tenantId);

        List<OrganizeEntity> allList = organizeService.getListForTenant(tenantId);
        OrganizeEntity entity = organizeService.getInfo(id,tenantId);
        if (!"0".equals(id)) {
            allList.remove(entity);
        }
        List<OrganizeEntity> data = allList.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
        List<OrganizeByAuthModel> models = JsonUtil.getJsonToList(data, OrganizeByAuthModel.class);
        if (!userProvider.get().getIsAdministrator()) {
            // 通过权限转树
            List<OrganizeAdministratorEntity> listss = organizeAdministratorService.getOrganizeAdministratorEntity(UserProvider.getLoginUserId(),tenantId);
            Set<String> orgIds = new HashSet<>(16);
            // 判断自己是哪些组织的管理员
            listss.stream().forEach(t-> {
                if (t != null) {
                    if (t.getThisLayerSelect() != null && t.getThisLayerSelect() == 1) {
                        orgIds.add(t.getOrganizeId());
                    }
                    if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
                        List<String> underOrganizations = organizeService.getUnderOrganizations(t.getOrganizeId(),tenantId);
                        orgIds.addAll(underOrganizations);
                    }
                }
            });
            List<String> list1 = new ArrayList<>(orgIds);
            // 得到所有有权限的组织
            List<OrganizeEntity> organizeName = organizeService.getOrganizeName(list1);
            models = JsonUtil.getJsonToList(organizeName, OrganizeByAuthModel.class);
        }

        // 判断当前编辑的权限时候是否有上级
        if (entity != null) {
            if (models.stream().filter(t -> t.getId().equals(entity.getParentId())).findFirst().orElse(null) == null) {
                OrganizeEntity info = organizeService.getInfo(entity.getParentId(),tenantId);
                if (info != null) {
                    OrganizeByAuthModel jsonToBean = JsonUtil.getJsonToBean(info, OrganizeByAuthModel.class);
                    jsonToBean.setDisabled(true);
                    models.add(jsonToBean);
                }
            }
        }
        List<OrganizeByAuthModel> finalModels = models;
        models.forEach(t -> {
            if (PermissionConst.COMPANY.equals(t.getType())) {
                t.setIcon("icon-jk icon-jk-tree-organization3");
            } else {
                t.setIcon("icon-jk icon-jk-tree-department1");
            }
            // 处理断层
            if (StringUtil.isNotEmpty(t.getOrganizeIdTree())) {
                List<String> list1 = new ArrayList<>();
                String[] split = t.getOrganizeIdTree().split(",");
                list1 = Arrays.asList(split);
                List<String> list = new ArrayList<>(16);
                list1.forEach(orgId -> {
                    if (StringUtil.isNotEmpty(orgId)) {
                        list.add(orgId);
                    }
                });
                t.setOrganizeIds(list);
                t.setOrganize(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/",tenantId));
                Collections.reverse(list1);
                for (String orgId : list1) {
                    OrganizeModel organizeEntity1 = finalModels.stream().filter(organizeEntity -> organizeEntity.getId().equals(orgId)).findFirst().orElse(null);
                    if (organizeEntity1 != null && !organizeEntity1.getId().equals(t.getId())) {
                        t.setParentId(organizeEntity1.getId());
                        String[] split1 = t.getOrganizeIdTree().split(organizeEntity1.getId());
                        if (split1.length > 1) {
                            t.setFullName(organizeService.getFullNameByOrgIdTree(split1[1], "/",tenantId));
                        }
                        break;
                    }
                }
            }
        });
        List<SumTree<OrganizeByAuthModel>> trees = TreeDotUtils.convertListToTreeDot(models);
        List<OrganizeSelectorByAuthVO> listVO = JsonUtil.getJsonToList(trees, OrganizeSelectorByAuthVO.class);
        listVO.forEach(t -> {
            t.setFullName(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/",tenantId));
        });
        ListVO vo = new ListVO();
        vo.setList(listVO);
        return ActionResult.success(vo);
    }


    /**
     * 通过组织id获取岗位列表
     *
     * @param organizeIds 组织id数组
     * @return 岗位列表
     */
    @ApiOperation("获取岗位列表通过组织id数组")
    @PostMapping("/Position/getListByOrgIds/{tenantId}")
    public ActionResult<ListVO<PermissionModel>> getPositionListByOrganizeIds(@PathVariable("tenantId") String tenantId, @RequestBody @Valid Map<String, List<String>> organizeIds) {
        List<PermissionModel> PositionModelAll = new LinkedList<>();
        for (String organizeId : organizeIds.get("organizeIds")) {
            OrganizeEntity info = organizeService.getInfo(organizeId, tenantId);
            if (info != null) {
                PermissionModel parentModel = new PermissionModel();
                List<PositionEntity> list = positionService.getListByOrgIdAndTenantId(organizeId, tenantId);
                List<PermissionModel> positionModels = JsonUtil.getJsonToList(list, PermissionModel.class);
                parentModel.setHasChildren(true);
                parentModel.setFullName(info.getFullName());
                parentModel.setId(info.getId());
                parentModel.setChildren(positionModels);
                PositionModelAll.add(parentModel);
            }
        }
        ListVO vo = new ListVO();
        vo.setList(PositionModelAll);
        return ActionResult.success(vo);
    }


    /**
     * 通过组织id获取角色列表
     *
     * @param organizeIds 组织id数组
     * @return 角色列表
     */
    @ApiOperation("获取角色列表通过组织id数组")
    @PostMapping("/Role/getListByOrgIds/{tenantId}")
    public ActionResult<ListVO<RoleModel>> getRoleListByOrganizeIds(@PathVariable("tenantId") String tenantId, @RequestBody @Valid Map<String, List<String>> organizeIds) {
//        ListVO<RoleModel> listByOrganizeIds = roleApi.getListByOrganizeIds(tenantId, organizeIds);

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
         return ActionResult.success(vo);
    }

    /**
     * 新增用户，添加租户id
     * userCrForm新增roleId=513981912872651013
     *
     * @param userCrForm 参数
     * @return
     * @throws Exception
     */

    @PostMapping("/User")
    public ActionResult<String> create(@RequestBody @Valid UserCrForm userCrForm) throws Exception {

//        return userApi.createByTenantId(userCrForm);
        UserEntity entity = JsonUtil.getJsonToBean(userCrForm, UserEntity.class);
        entity.setPassword("4a7d1ed414474e4033ac29ccb8653d9b");
        String tenantId = userCrForm.getTenantId();
        if (tenantId != null && !"".equals(tenantId) && !"null".equals(tenantId)) {
            entity.setTenantId(tenantId);
        }
        //设置租户管理员
        entity.setRoleId("513981912872651013");
        //获取头像
        String oldHeadIcon = entity.getHeadIcon();
        if (StringUtil.isEmpty(oldHeadIcon)) {
            entity.setHeadIcon("001.png");
        } else {
            //获取头像
            String[] headIcon = oldHeadIcon.split("/");
            if (headIcon.length > 0) {
                entity.setHeadIcon(headIcon[headIcon.length - 1]);
            }
        }
        if (userService.isExistByAccount(userCrForm.getAccount())) {
            return ActionResult.fail("账户名称不能重复");
        }
        // 如果账号被锁定
        if ("2".equals(String.valueOf(entity.getEnabledMark()))) {
            entity.setUnlockTime(null);
            entity.setLogErrorCount(0);
        }
        userService.create(entity);
        threadPoolExecutor.execute(() -> {
            try {
                //添加用户之后判断是否需要同步到企业微信
                synThirdInfoApi.createUserSysToQy(new SynThirdQyModel(false, entity, ""));
                //添加用户之后判断是否需要同步到钉钉
                synThirdInfoApi.createUserSysToDing(new SynThirdQyModel(false, entity, ""));
            } catch (Exception e) {
                log.error("添加用户之后同步失败到企业微信或钉钉失败，异常：" + e.getMessage());
            }
        });
        String catchKey = cacheKeyUtil.getAllUser();
        if (redisUtil.exists(catchKey)) {
            redisUtil.remove(catchKey);
        }
        entity.setPassword(Md5Util.getStringMd5("0000"));
        PullUserUtil.syncUser(entity, "create", entity.getTenantId());
        return ActionResult.success(MsgCode.SU001.get());
    }

    /**
     * 租户管理员用户列表，带租户id和组织id，
     * roleId写死在sql ，用编码去查询是租户管理员角色的用户
     *
     * @param pagination
     * @return
     */
    @GetMapping("/User")
    public ActionResult<PageListVO<UserListVO>> getListForTenant(@RequestParam("tenantId") String tenantId, PaginationUser pagination) {

        List<UserEntity> userList = new ArrayList<>();
        if (tenantId != null && !"".equals(tenantId) && !"null".equals(tenantId)) {
            userList = userService.getListForTenant(pagination, pagination.getOrganizeId(), false, true, tenantId);
        }
        List<UserListVO> list = new ArrayList<>();

        for (UserEntity userEntity : userList) {
            UserListVO userVO = JsonUtil.getJsonToBean(userEntity, UserListVO.class);
            // 时间小于当前时间则判断已解锁
            // 添加非空检查
            if (userVO != null) {
                if (userVO.getEnabledMark() != null && userVO.getEnabledMark() != 0) {
                    if (Objects.nonNull(userEntity.getUnlockTime()) && userEntity.getUnlockTime().getTime() > System.currentTimeMillis()) {
                        userVO.setEnabledMark(2);
                    } else if (Objects.nonNull(userEntity.getUnlockTime()) && userEntity.getUnlockTime().getTime() < System.currentTimeMillis()) {
                        userVO.setEnabledMark(1);
                    }
                }
                List<UserRelationEntity> orgRelationByUserId = userRelationService.getAllOrgRelationByUserId(userEntity.getId(), tenantId);
                // 储存组织id信息
                StringBuilder organize = new StringBuilder();
                for (UserRelationEntity userRelationEntity : orgRelationByUserId) {
                    // 获取组织id详情
                    OrganizeEntity entity = organizeService.getInfo(userRelationEntity.getObjectId(), tenantId);
                    if (entity != null) {
                        // 获取到组织树
                        String organizeIdTree = entity.getOrganizeIdTree();
                        if (StringUtil.isNotEmpty(organizeIdTree)) {
                            // 获取到组织id集合
                            String[] orgId = organizeIdTree.split(",");
                            List<OrganizeEntity> organizeName = organizeService.getOrganizeNameSort(Arrays.asList(orgId));
                            // 单个组织储存在这里
                            StringBuilder orgName = new StringBuilder();
                            for (OrganizeEntity organizeEntity : organizeName) {
                                orgName.append("/" + organizeEntity.getFullName());
                            }
                            if (orgName.length() > 0) {
                                organize.append(";" + orgName.toString().replaceFirst("/", ""));
                            }
                        }
                    }
                }
                if (organize.length() > 0) {
                    userVO.setOrganize(organize.toString().replaceFirst(";", ""));
                }
                list.add(userVO);
            }
        }
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        return ActionResult.page(list, paginationVO);

    }

    /**
     * 用户详情
     *
     * @param id
     * @param tenantId
     * @return
     * @throws DataException
     */
    @ApiOperation("获取用户信息")
    @GetMapping("/User/{id}")
    public ActionResult<UserInfoVO> getInfoDetailForTenant(@PathVariable("id") String id, @RequestParam("tenantId") String tenantId) throws DataException {

        UserEntity entity = userService.getInfoForTenantId(id, tenantId);
        if (entity == null) {
            return ActionResult.fail("用户不存在");
        }
        if (entity.getEnabledMark() != 0) {
            if (Objects.nonNull(entity.getUnlockTime()) && entity.getUnlockTime().getTime() > System.currentTimeMillis()) {
                entity.setEnabledMark(2);
            } else if (Objects.nonNull(entity.getUnlockTime()) && entity.getUnlockTime().getTime() < System.currentTimeMillis()) {
                entity.setEnabledMark(1);
            }
        }

        QueryWrapper<UserRelationEntity> roleQuery = new QueryWrapper<>();
        if (tenantId != null && !"".equals(tenantId)) {
            roleQuery.lambda().eq(UserRelationEntity::getTenantId, tenantId);
        }
        roleQuery.lambda().eq(UserRelationEntity::getUserId, id);
        roleQuery.lambda().eq(UserRelationEntity::getObjectType, PermissionConst.ROLE);
        List<String> roleIdList = new ArrayList<>();
        for (UserRelationEntity ure : userRelationService.list(roleQuery)) {
            roleIdList.add(ure.getObjectId());
        }

        entity.setHeadIcon(UploaderUtil.uploaderImg(entity.getHeadIcon()));
        // 得到组织树
        UserInfoVO vo = JsonUtilEx.getJsonToBeanEx(entity, UserInfoVO.class);
        vo.setRoleId(String.join(",", roleIdList));

        // 获取组织id数组
        QueryWrapper<UserRelationEntity> query = new QueryWrapper<>();
        if (tenantId != null && !"".equals(tenantId)) {
            query.lambda().eq(UserRelationEntity::getTenantId, tenantId);
        }
        query.lambda().eq(UserRelationEntity::getUserId, id);
        query.lambda().eq(UserRelationEntity::getObjectType, PermissionConst.ORGANIZE);
        List<String> organizeIds = new ArrayList<>();
        userRelationService.list(query).forEach(u -> {
            organizeIds.add(u.getObjectId());
        });

        // 岗位装配
        QueryWrapper<UserRelationEntity> positionQuery = new QueryWrapper<>();
        if (tenantId != null && !"".equals(tenantId)) {
            query.lambda().eq(UserRelationEntity::getTenantId, tenantId);
        }
        positionQuery.lambda().eq(UserRelationEntity::getUserId, id);
        positionQuery.lambda().eq(UserRelationEntity::getObjectType, PermissionConst.POSITION);
        String positionIds = "";
        for (UserRelationEntity ure : userRelationService.list(positionQuery)) {
            PositionEntity info = positionService.getInfo(ure.getObjectId(), tenantId);
            if (info != null) {
                positionIds = positionIds + "," + ure.getObjectId();
            }
        }
        if (positionIds.length() > 0) {
            vo.setPositionId(positionIds.substring(1));
        } else {
            vo.setPositionId(null);
        }
        // 设置分组id
        List<UserRelationEntity> listByObjectType = userRelationService.getListByObjectType(entity.getId(), PermissionConst.GROUP, tenantId);
        StringBuilder groupId = new StringBuilder();
        listByObjectType.stream().forEach(t -> groupId.append("," + t.getObjectId()));
        if (groupId.length() > 0) {
            vo.setGroupId(groupId.toString().replaceFirst(",", ""));
        }
        vo.setOrganizeIdTree(PermissionUtil.getOrgIdsTree(organizeIds, 1, organizeService));
        return ActionResult.success(vo);

    }


    /**
     * 修改用户
     *
     * @param userUpForm 表单参数
     * @param id         主键值
     */
    @UserPermission
    @ApiOperation("修改用户")
    @PutMapping("/User/{id}/{tenantId}")
    public ActionResult<String> update(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId, @RequestBody @Valid UserUpForm userUpForm) throws Exception {
//        return userApi.updateForTenant(id, tenantId, userUpForm);
        UserEntity entity = JsonUtil.getJsonToBean(userUpForm, UserEntity.class);
        if (tenantId!=null&&!"".equals(tenantId)&&!"null".equals(tenantId)){
            entity.setTenantId(tenantId);
        }
        //将禁用的id加进数据
        UserEntity originUser = userService.getInfoForTenantId(id,entity.getTenantId());
        // 如果是管理员的话
        if ("1".equals(String.valueOf(originUser.getIsAdministrator()))) {
            UserInfo operatorUser = userProvider.get();
            log.info("获取token");
            // 管理员可以修改自己，但是无法修改其他管理员
            if (operatorUser.getIsAdministrator()) {
                if (originUser.getEnabledMark() != 0 && entity.getEnabledMark() == 0) {
                    return ActionResult.fail("无法禁用管理员用户");
                }
                log.info("准备获取token的userId");
                if (!"admin".equals(userService.getInfoForTenantId(operatorUser.getUserId(),tenantId).getAccount())) {
                    if (operatorUser.getUserId()!=null&&!operatorUser.getUserId().equals(id)) {
                        return ActionResult.fail("管理员只能修改自己，不能修改其他管理员");
                    }
                }
            } else {
                return ActionResult.fail("无法修改管理员账户");
            }
        }
        //直属主管不能是自己
        if (id.equals(userUpForm.getManagerId())) {
            return ActionResult.fail("直属主管不能是自己");
        }
        if (!originUser.getAccount().equals(entity.getAccount())) {
            if (userService.isExistByAccount(entity.getAccount())) {
                return ActionResult.fail("账户名称不能重复");
            }
        }
        // 验证是否有十级的上下级,验证直属主管是否是自己的下属
        boolean subordinate = userService.isSubordinate(id, userUpForm.getManagerId(),tenantId);
        if (subordinate) {
            return ActionResult.fail("直属主管不能是我的下属用户");
        }
        // 如果账号被锁定
        if ("2".equals(String.valueOf(entity.getEnabledMark()))) {
            entity.setUnlockTime(null);
            entity.setLogErrorCount(0);
        }
        // 如果原来是锁定，现在不锁定，则置空错误次数
        if (originUser.getEnabledMark() == 2 && entity.getEnabledMark() == 1) {
            entity.setUnlockTime(null);
            entity.setLogErrorCount(0);
        }
        boolean flag = userService.update(id, entity);
        log.info("用户表成功，进入线程池");
        threadPoolExecutor.execute(() -> {
            try {
                //修改用户之后判断是否需要同步到企业微信
                synThirdInfoApi.updateUserSysToQy(new SynThirdQyModel(false, entity, ""));
                //修改用户之后判断是否需要同步到钉钉
                synThirdInfoApi.updateUserSysToDing(new SynThirdQyModel(false, entity, ""));
            } catch (Exception e) {
                log.error("修改用户之后同步失败到企业微信或钉钉失败，异常：" + e.getMessage());
            }
        });
        log.info("线程池结束");
        if (!flag) {
            return ActionResult.fail(MsgCode.FA002.get());
        }
        // 删除在线的用户
        userService.delCurUserForTenant(id,entity.getTenantId());
        log.info("删除在线用户成功");
        PullUserUtil.syncUser(entity, "update", entity.getTenantId());
        return ActionResult.success(MsgCode.SU004.get());
    }


    /**
     * 删除用户
     *
     * @param id 主键值
     * @return ignore
     */
    @UserPermission
    @ApiOperation("删除用户")
    @DeleteMapping("/User/{id}/{tenantId}")
    public ActionResult<String> deleteForTenant(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId) {
//        return userApi.deleteForTenant(id, tenantId);
        UserEntity entity = userService.getInfoForTenantId(id,tenantId);
        if (entity != null) {
            if ("1".equals(String.valueOf(entity.getIsAdministrator()))) {
                return ActionResult.fail("无法删除管理员账户");
            }
            //判断是否是部门主管
            if (organizeService.getListForTenant(tenantId).stream().filter(t -> id.equals(t.getManager())).collect(Collectors.toList()).size() > 0) {
                return ActionResult.fail("此用户为某部门主管，无法删除");
            }
            // 有下属不允许删除
            if (userService.getListByManagerIdForTenant(id, null,tenantId).size() > 0) {
                return ActionResult.fail("此用户有下属，无法删除");
            }
//            String tenantId = StringUtil.isEmpty(userProvider.get().getTenantId()) ? "" : userProvider.get().getTenantId();
            String catchKey = tenantId + "allUser";
            if (redisUtil.exists(catchKey)) {
                redisUtil.remove(catchKey);
            }
            userService.delete(entity);
            threadPoolExecutor.execute(() -> {
                try {
                    //删除用户之后判断是否需要同步到企业微信
                    synThirdInfoApi.deleteUserSysToQy(new SysThirdDeleteModel(false, id, ""));
                    //删除用户之后判断是否需要同步到钉钉
                    synThirdInfoApi.deleteUserSysToDing(new SysThirdDeleteModel(false, id, ""));
                } catch (Exception e) {
                    log.error("删除用户之后同步失败到企业微信或钉钉失败，异常：" + e.getMessage());
                }
            });
            userService.delCurUserForTenant(entity.getId(),entity.getTenantId());
            PullUserUtil.syncUser(entity, "delete", entity.getTenantId());
            return ActionResult.success(MsgCode.SU003.get());
        }
        return ActionResult.fail(MsgCode.FA003.get());
    }


    /**
     * 导出excel
     *
     * @param dataType   导出方式
     * @param pagination 分页
     * @return ignore
     */
    @ApiOperation("导出excel")
    @GetMapping("/User/ExportExcel")
    public ActionResult<DownloadVO> Export(String dataType, String selectKey, PaginationUser pagination, String tenantId) {
        // 导出
        DownloadVO vo = userService.exportExcelForTenant(dataType, selectKey, pagination, tenantId);

        return ActionResult.success(vo);
    }

    /**
     * 模板下载
     *
     * @return ignore
     */
    @ApiOperation("模板下载")
    @GetMapping("/User/TemplateDownload")
    public ActionResult<DownloadVO> TemplateDownload() {
        UserInfo userInfo = userProvider.get();
        DownloadVO vo = DownloadVO.builder().build();
        try {
            vo.setName("用户信息.xlsx");
            vo.setUrl(UploaderUtil.uploaderFile("/api/file/DownloadModel?encryption=", "用户信息" +
                    ".xlsx" + "#" + "Temporary"));
        } catch (Exception e) {
            log.error("信息导出Excel错误:" + e.getMessage());
        }
        return ActionResult.success(vo);
    }


    /**
     * 导入数据
     *
     * @param data 加入租户id
     * @return ignore
     */
    @ApiOperation("导入数据")
    @PostMapping("/User/ImportData")
    public ActionResult<UserImportVO> ImportData(@RequestBody UserExportVO data) {
        List<UserExportVO> dataList = JsonUtil.getJsonToList(data.getList(), UserExportVO.class);
        String tenantId = data.getTenantId();
        //导入数据
        UserImportVO result = userService.importData(dataList, tenantId);
        return ActionResult.success(result);
    }

    /**
     * 导出错误报告
     *
     * @param data 加入租户id
     * @return ignore
     */
    @ApiOperation("导出错误报告")
    @PostMapping("/User/ExportExceptionData")
    public ActionResult<DownloadVO> exportExceptionData(@RequestBody UserExportVO data) {
        List<UserExportVO> dataList = JsonUtil.getJsonToList(data.getList(), UserExportVO.class);
        String tenantId = data.getTenantId();
        //生成Excel
        DownloadVO vo = userService.exportExceptionData(dataList, tenantId);
        return ActionResult.success(vo);
    }

    /*= different =*/


    /**
     * 上传文件(excel)
     *
     * @return ignore
     */
    @ApiOperation("上传文件")
    @PostMapping("/User/Uploader")
    public ActionResult<Object> Uploader() {
        List<MultipartFile> list = UpUtil.getFileAll();
        MultipartFile file = list.get(0);
        if (file.getOriginalFilename().endsWith(".xlsx") || file.getOriginalFilename().endsWith(".xls")) {
            String fileName = RandomUtil.uuId() + "." + UpUtil.getFileType(file);
            // 上传文件
            FileInfo fileInfo = fileUploadApi.uploadFile(file, fileApi.getPath(FileTypeConstant.TEMPORARY), fileName);
            DownloadVO vo = DownloadVO.builder().build();
            vo.setName(fileInfo.getFilename());
            return ActionResult.success(vo);
        } else {
            return ActionResult.fail("选择文件不符合导入");
        }
    }

    /**
     * 解绑
     *
     * @return ignore
     */
    @UserPermission
    @ApiOperation("解绑")
    @DeleteMapping("/socials/{id}/{tenantId}")
    public ActionResult deleteSocials(@RequestParam(value = "userId", required = false) String userId, @PathVariable("id") String id, @PathVariable("tenantId") String tenantId) {
        SocialsUserEntity byId = socialsUserService.getById(id);
        if (tenantId != null && !"".equals(tenantId) && !"null".equals(tenantId)) {
            if (byId != null && byId.getTenantId() != null && !byId.getTenantId().equals(tenantId)) {
                return ActionResult.fail("解绑失败");
            }
        }
        UserInfo userInfo = userProvider.get();
        boolean b = socialsUserService.removeById(id);
        if (b) {
            //多租户开启-解除绑定
            if (configValueUtil.isMultiTenancy()) {
                String param = "?userId=" + userInfo.getUserId() + "&tenantId=" + userInfo.getTenantId() + "&socialsType=" + byId.getSocialType();
                JSONObject object = HttpUtil.httpRequest(configValueUtil.getMultiTenancyUrl() + "socials" + param, "DELETE", null);
                if (object == null || "500".equals(object.get("code").toString()) || "400".equals(object.getString("code"))) {
                    return ActionResult.fail("多租户解绑失败");
                }
            }
            return ActionResult.success("解绑成功");
        }
        return ActionResult.fail("解绑失败");
    }

    /**
     * 导入预览
     *
     * @return
     */
    @ApiOperation("导入预览")
    @GetMapping("/ImportPreview")
    public ActionResult ImportPreview(String fileName) throws ImportException {
        try {
            // 获取文件
            byte[] bytes = fileUploadApi.getByte(fileName, fileApi.getPath(FileTypeConstant.TEMPORARY));
            @Cleanup InputStream inputStream = new ByteArrayInputStream(bytes);
            // 得到数据
            List<UserExportVO> personList = ExcelUtil.importExcelByInputStream(inputStream, 0, 1, UserExportVO.class);
            // 预览数据
            Map<String, Object> map = userService.importPreview(personList);
            return ActionResult.success(map);
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new ImportException(e.getMessage());
        }
    }


    /**
     * 修改用户密码
     *
     * @return ignore
     */
    @UserPermission
    @ApiOperation("修改用户密码")
    @PostMapping("/User/{id}/{tenantId}/Actions/ResetPassword")
    public ActionResult<String> modifyPassword(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId, @RequestBody @Valid UserResetPasswordForm userResetPasswordForm) {
        UserEntity entity = userService.getInfoForTenantId(id, tenantId);
        if (entity != null) {
            entity.setPassword(userResetPasswordForm.getUserPassword());
            userService.updatePassword(entity);
            userService.delCurUserForTenant(entity.getId(), entity.getTenantId());
            // 推送时使用表单中的密码
            entity.setPassword(userResetPasswordForm.getUserPassword());
            PullUserUtil.syncUser(entity, "modifyPassword", entity.getTenantId());
            return ActionResult.success(MsgCode.SU005.get());
        }
        return ActionResult.success("操作失败,用户不存在");
    }


    /**
     * 获取用户列表
     *
     * @param
     * @return ignore
     */
    @ApiOperation("获取用户授权列表")
    @GetMapping("/socials")
    public ActionResult getList(@RequestParam(value = "userId", required = false) String userId, @RequestParam(value = "tenantId", required = false) String tenantId) {
        if (StringUtil.isEmpty(userId)) {
            userId = userProvider.get().getUserId();
        }
        List<Map<String, Object>> platformInfos = SocialsAuthEnum.getPlatformInfos();
        String s = JSONArray.toJSONString(platformInfos);
        List<SocialsUserVo> socialsUserVos = JsonUtil.getJsonToList(s, SocialsUserVo.class);
        List<SocialsConfig.Config> config = socialsConfig.getConfig();
        List<SocialsUserVo> res = new ArrayList<>();
        if (config == null) {
            return ActionResult.fail("第三方登录未配置！");
        }
        config.stream().forEach(item -> {
            socialsUserVos.stream().forEach(item2 -> {
                if (item2.getEnname().toLowerCase().equals(item.getProvider())) {
                    res.add(item2);
                }
            });
        });
        //查询绑定信息
        List<SocialsUserEntity> listByUserId = socialsUserService.getListByUserId(userId, tenantId);
        List<SocialsUserModel> listModel = JsonUtil.getJsonToList(listByUserId, SocialsUserModel.class);
        res.stream().forEach(item -> {
            listModel.stream().forEach(item2 -> {
                if (item.getEnname().equals(item2.getSocialType())) item.setEntity(item2);
            });
        });
        return ActionResult.success(res);
    }


    /**
     * 更新用户状态
     *
     * @param id 主键值
     * @return ignore
     */
    @ApiOperation("更新用户状态")
    @PutMapping("/User/{id}/{tenantId}/Actions/State")
    public ActionResult<String> disable(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId) throws Exception {
        UserEntity entity = userService.getInfoForTenantId(id, tenantId);
        if (entity != null) {
            if ("1".equals(String.valueOf(entity.getIsAdministrator()))) {
                return ActionResult.fail("无法修改管理员账户状态");
            }
            if (entity.getEnabledMark() != null) {
                if ("1".equals(String.valueOf(entity.getEnabledMark()))) {
                    entity.setEnabledMark(0);
                    userService.delCurUserForTenant(entity.getId(), tenantId);
                    userService.update(id, entity);
                } else {
                    entity.setEnabledMark(1);
                    userService.update(id, entity);
                }
            } else {
                entity.setEnabledMark(1);
                userService.update(id, entity);
            }
            return ActionResult.success(MsgCode.SU005.get());
        }
        return ActionResult.success("操作失败,用户不存在");
    }

    /**
     * 解除锁定
     *
     * @param id 主键值
     * @return ignore
     */
    @ApiOperation("解除锁定")
    @PutMapping("/User/{id}/{tenantId}/Actions/unlock")
    public ActionResult<String> unlock(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId) throws Exception {
        UserEntity entity = userService.getInfoForTenantId(id, tenantId);
        if (entity != null) {
            // 状态变成正常
            entity.setEnabledMark(1);
            entity.setUnlockTime(null);
            entity.setLogErrorCount(0);
            entity.setId(id);
            userService.updateById(entity);
            return ActionResult.success(MsgCode.SU005.get());
        }
        return ActionResult.success("操作失败,用户不存在");
    }

    /**
     * 根据组织id获取用户下拉框列表
     *
     * @return
     */
    @ApiOperation("根据组织id和租户id获取用户下拉框列表")
    @PostMapping("/User/GetListByAuthorize/{organizeId}/{tenantId}")
    public ActionResult<ListVO<UserByRoleVO>> imUserSelectors(@PathVariable("organizeId") String organizeId, @PathVariable("tenantId") String tenantId, @RequestBody Page page) {
        List<UserByRoleVO> jsonToList = userService.getListByAuthorize(organizeId, page, tenantId);
        ListVO listVO = new ListVO();
        listVO.setList(jsonToList);
        return ActionResult.success(listVO);
    }


}
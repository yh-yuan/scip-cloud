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
import scip.permission.entity.OrganizeEntity;
import scip.permission.entity.PositionEntity;
import scip.permission.entity.SocialsUserEntity;
import scip.permission.entity.UserEntity;
import scip.permission.entity.UserRelationEntity;
import scip.permission.model.organize.OrganizeDepartSelectorListVO;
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
import scip.permission.rest.PullUserUtil;
import scip.permission.service.GroupService;
import scip.permission.service.OrganizeAdministratorService;
import scip.permission.service.OrganizeService;
import scip.permission.service.PositionService;
import scip.permission.service.SocialsUserService;
import scip.permission.service.UserRelationService;
import scip.permission.service.UserService;
import scip.permission.util.PermissionUtil;
import scip.permission.util.socials.SocialsAuthEnum;
import scip.permission.util.socials.SocialsConfig;
import scip.util.ExcelUtil;
import scip.util.JsonUtil;
import scip.util.JsonUtilEx;
import scip.util.RandomUtil;
import scip.util.RedisUtil;
import scip.util.StringUtil;
import scip.util.UpUtil;
import scip.util.UploaderUtil;
import scip.util.UserProvider;
import scip.util.wxutil.HttpUtil;

import javax.validation.Valid;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executor;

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


    /**
     * 获取分组管理下拉框
     *
     * @param tenantId
     * @return
     */
    @ApiOperation("获取分组管理下拉框")
    @GetMapping("/Group/Selector")
    public ActionResult<List<GroupSelectorVO>> selector(@RequestParam("tenantId") String tenantId) {
        List<GroupSelectorVO> selector = groupApi.selector(tenantId);

        return ActionResult.success(selector);
    }

    @ApiOperation("获取部门下拉框")
    @GetMapping("/Organize/Department/Selector/{id}/{tenantId}")
    public ActionResult<ListVO<OrganizeDepartSelectorListVO>> getListDepartment(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId) {

        ListVO<OrganizeDepartSelectorListVO> listDepartmentForTenant = organizeApi.getListDepartmentForTenant(id, tenantId);
        return ActionResult.success(listDepartmentForTenant);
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
        ListVO<Map<String, Object>> mapListVO = dictionaryDataApi.allBindDictionary(tenantId);
        return ActionResult.success(mapListVO);
    }

    /**
     * 获取组织下拉框列表
     *
     * @return
     */
    @ApiOperation("获取组织下拉框列表")
    @GetMapping("/Department/SelectorByAuth/{id}")
    public ActionResult<ListVO<OrganizeSelectorByAuthVO>> getDepartmentSelectorByAuth(@PathVariable("id") String id, @RequestParam("tenantId") String tenantId) {

        ListVO<OrganizeSelectorByAuthVO> departmentSelectorByAuth = organizeApi.getDepartmentSelectorByAuth(id, tenantId);

        return ActionResult.success(departmentSelectorByAuth);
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
        ListVO<RoleModel> listByOrganizeIds = roleApi.getListByOrganizeIds(tenantId, organizeIds);
        return ActionResult.success(listByOrganizeIds);
    }

    /**
     * 新增用户，添加租户id
     *
     * @param userCrForm
     * @return
     * @throws Exception
     */

    @PostMapping("/User")
    public ActionResult<String> create(@RequestBody @Valid UserCrForm userCrForm) throws Exception {

        return userApi.createByTenantId(userCrForm);
    }

    /**
     * 用户列表，带租户id
     *
     * @param pagination
     * @return
     */
    @GetMapping("/User")
    public ActionResult<PageListVO<UserListVO>> getListForTenant(@RequestParam("tenantId") String tenantId, PaginationUser pagination) {

        List<UserEntity> userList = new ArrayList<>();
        if (tenantId != null && !"".equals(tenantId)) {
            userList = userService.getList(pagination, pagination.getOrganizeId(), false, true, tenantId);
        } else {
            userList = userService.getList(pagination, pagination.getOrganizeId(), false, true);

        }
        List<UserListVO> list = new ArrayList<>();
        for (UserEntity userEntity : userList) {
            UserListVO userVO = JsonUtil.getJsonToBean(userEntity, UserListVO.class);
            // 时间小于当前时间则判断已解锁
            // 添加非空检查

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

        UserEntity entity = userService.getInfoForTenantId(id,tenantId);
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
            PositionEntity info = positionService.getInfo(ure.getObjectId(),tenantId);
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
        return userApi.updateForTenant(id, tenantId, userUpForm);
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
        return userApi.deleteForTenant(id, tenantId);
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
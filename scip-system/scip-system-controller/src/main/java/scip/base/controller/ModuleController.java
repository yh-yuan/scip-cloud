package scip.base.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.util.ObjectUtils;
import scip.app.AppApi;
import scip.base.ModuleApi;
import scip.base.UserInfo;
import scip.base.entity.SystemEntity;
import scip.base.model.online.VisualMenuModel;
import scip.base.service.ModuleDataAuthorizeSchemeService;
import scip.base.service.SystemService;
import scip.base.util.visualUtil.PubulishUtil;
import scip.base.vo.DownloadVO;
import scip.constant.MsgCode;
import scip.emnus.ModuleTypeEnum;
import scip.entity.AppDataEntity;
import scip.exception.DataException;
import scip.base.ActionResult;
import scip.base.vo.ListVO;
import scip.base.model.module.*;
import scip.base.entity.ModuleEntity;
import scip.intercept.IgnoreTenant;
import scip.model.AppObjectDataModel;
import scip.model.UserMenuModel;
import scip.base.service.ModuleService;
import scip.base.model.module.MenuSelectVO;
import scip.permission.AuthorizeApi;
import scip.permission.entity.AuthorizeEntity;
import scip.permission.entity.RoleEntity;
import scip.permission.entity.UserRelationEntity;
import scip.permission.model.authorize.AuthorizeVO;
import scip.permission.service.AuthorizeService;
import scip.util.*;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.newtreeutil.TreeDotUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统功能
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "系统菜单", value = "menu")
@RestController
@RequestMapping("/Menu")
public class ModuleController implements ModuleApi {

    @Autowired
    private ModuleService moduleService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private CacheKeyUtil cacheKeyUtil;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private PubulishUtil pubulishUtil;
    @Autowired
    private SystemService systemService;
    @Autowired
    private AppApi appApi;
    @Autowired
    private AuthorizeService authorizeService;
    @Autowired
    private ModuleDataAuthorizeSchemeService moduleDataAuthorizeSchemeService;


    @GetMapping("/getMenuIdByModuleIdForApp")
    public String getMenuIdByModuleIdForApp(@RequestParam("moduleId") String moduleId) {
        return moduleDataAuthorizeSchemeService.getMenuIdForApp(moduleId);
    }

    /**
     * 获取菜单列表
     *
     * @param paginationMenu
     * @return
     */
    @ApiOperation("获取菜单列表")
    @GetMapping("/ModuleBySystem/{systemId}")
    public ActionResult<ListVO<MenuListVO>> list(@PathVariable("systemId") String systemId, PaginationMenu paginationMenu) {
        // 获取系统菜单
        List<ModuleEntity> data = moduleService.getList(systemId, paginationMenu.getCategory(), paginationMenu.getKeyword(), null, null, null);
        List<UserMenuModel> list = JsonUtil.getJsonToList(data, UserMenuModel.class);
        List<SumTree<UserMenuModel>> menuList = scip.util.treeutil.newtreeutil.TreeDotUtils.convertListToTreeDot(list);
        List<MenuListVO> menuvo = JsonUtil.getJsonToList(menuList, MenuListVO.class);
        ListVO vo = new ListVO();
        vo.setList(menuvo);
        return ActionResult.success(vo);
    }

    /**
     * 获取菜单列表(下拉框)
     *
     * @param category 分类
     * @param id       主键
     * @return ignore
     */
    @ApiOperation("获取菜单列表(下拉框)")
    @GetMapping("/Selector/{id}")
    public ActionResult<ListVO<MenuSelectVO>> treeView(String category, @PathVariable("id") String id) {
        String systemId = userProvider.get().getSystemId();
        List<ModuleEntity> data = moduleService.getList(systemId, category, null, "1", "1", null);
        if (!"0".equals(id)) {
            data.remove(moduleService.getInfo(id));
        }
        List<UserMenuModel> list = JsonUtil.getJsonToList(data, UserMenuModel.class);
        List<SumTree<UserMenuModel>> menuList = scip.util.treeutil.newtreeutil.TreeDotUtils.convertListToTreeDotFilter(list);
        List<MenuSelectVO> menuvo = JsonUtil.getJsonToList(menuList, MenuSelectVO.class);
        ListVO vo = new ListVO();
        vo.setList(menuvo);
        return ActionResult.success(vo);
    }

    /**
     * 通过系统id获取菜单列表(下拉框)
     *
     * @param category 分类
     * @param id       主键
     * @return ignore
     */
    @ApiOperation("通过系统id获取菜单列表(下拉框)")
    @GetMapping("/Selector/{id}/{systemId}")
    public ActionResult<ListVO<MenuSelectAllVO>> treeView(String category, @PathVariable("id") String id, @PathVariable("systemId") String systemId) {
        List<ModuleEntity> data = moduleService.getList(systemId, category, null, "1", "1", null);
        if (!"0".equals(id)) {
            data.remove(moduleService.getInfo(id));
        }
        List<UserMenuModel> list = JsonUtil.getJsonToList(data, UserMenuModel.class);
        if ("0".equals(systemId)) {
            List<SystemEntity> list1 = systemService.getList(null, true);
            list.forEach(t -> {
                if ("-1".equals(t.getParentId())) {
                    t.setParentId(t.getSystemId());
                }
            });
            List<UserMenuModel> jsonToList = JsonUtil.getJsonToList(list1, UserMenuModel.class);
            jsonToList.forEach(t -> {
                t.setType(0);
                t.setParentId("-1");
            });
            list.addAll(jsonToList);
        }
        List<SumTree<UserMenuModel>> menuList = TreeDotUtils.convertListToTreeDotFilter(list);
        List<MenuSelectAllVO> menuvo = JsonUtil.getJsonToList(menuList, MenuSelectAllVO.class);
        ListVO vo = new ListVO();
        vo.setList(menuvo);
        return ActionResult.success(vo);
    }

    /**
     * 获取菜单列表(下拉框)
     *
     * @param category 分类
     * @return ignore
     */
    @ApiOperation("获取菜单列表下拉框")
    @GetMapping("/Selector/All")
    public ActionResult<ListVO<MenuSelectAllVO>> menuSelect(String category) {
        List<ModuleEntity> data = moduleService.getList("0", category, null, null, "1", null);
        List<UserMenuModel> list = JsonUtil.getJsonToList(data, UserMenuModel.class);
//        if ("0".equals(systemId)) {
        List<SystemEntity> list1 = systemService.getList(null, true);
        list.forEach(t -> {
            if ("-1".equals(t.getParentId())) {
                t.setParentId(t.getSystemId());
            }
        });
        List<UserMenuModel> jsonToList = JsonUtil.getJsonToList(list1, UserMenuModel.class);
        jsonToList.forEach(t -> {
            t.setType(0);
            t.setParentId("-1");
        });
        list.addAll(jsonToList);
//        }
        List<SumTree<UserMenuModel>> menuList = TreeDotUtils.convertListToTreeDotFilter(list);
        List<MenuSelectAllVO> menuvo = JsonUtil.getJsonToList(menuList, MenuSelectAllVO.class);
        ListVO vo = new ListVO();
        vo.setList(menuvo);
        return ActionResult.success(vo);
    }


    /**
     * 获取菜单信息
     *
     * @param id 主键值
     * @return ignore
     * @throws DataException ignore
     */
    @ApiOperation("获取菜单信息")
    @GetMapping("/{id}")
    public ActionResult info(@PathVariable("id") String id) throws DataException {
        ModuleEntity entity = moduleService.getInfo(id);
        ModuleInfoVO vo = JsonUtilEx.getJsonToBeanEx(entity, ModuleInfoVO.class);
        return ActionResult.success(vo);
    }


    /**
     * 新建系统功能
     *
     * @param moduleCrForm 实体对象
     * @return ignore
     */
    @ApiOperation("新建系统功能")
    @PostMapping
    public ActionResult create(@RequestBody @Valid ModuleCrForm moduleCrForm) {
        ModuleEntity entity = JsonUtil.getJsonToBean(moduleCrForm, ModuleEntity.class);
        if (entity.getUrlAddress() != null) {
            entity.setUrlAddress(entity.getUrlAddress().trim());
        }
        if (moduleService.isExistByFullName(entity, moduleCrForm.getCategory(), moduleCrForm.getSystemId())) {
            return ActionResult.fail(MsgCode.EXIST001.get());
        }
        if (moduleService.isExistByEnCode(entity, moduleCrForm.getCategory(), moduleCrForm.getSystemId())) {
            return ActionResult.fail(MsgCode.EXIST002.get());
        }
        moduleService.create(entity);

        UserInfo userInfo = userProvider.get();
        if(!ObjectUtils.isEmpty(userInfo.getTenantId())){
            List<String> roleIds = userInfo.getRoleIds();
            List<AuthorizeEntity> saveOrUpdateAuthorizeEntitys = new ArrayList<>();
            for(String roleId: roleIds){
                AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                authorizeEntity.setItemId(entity.getId());
                authorizeEntity.setItemType("module");
                authorizeEntity.setObjectType("Role");
                authorizeEntity.setObjectId(roleId);
                authorizeEntity.setTenantId(userInfo.getTenantId());
                authorizeEntity.setCreatorTime(new Date());
                authorizeEntity.setId(RandomUtil.uuId());
                authorizeEntity.setSortCode(0l);
                saveOrUpdateAuthorizeEntitys.add(authorizeEntity);
            }
            if (CollectionUtil.isNotEmpty(saveOrUpdateAuthorizeEntitys)){
                authorizeService.saveOrUpdateBatch(saveOrUpdateAuthorizeEntitys);
            }
        }

        return ActionResult.success(MsgCode.SU001.get());
    }

    /**
     * 更新系统功能
     *
     * @param id           主键值
     * @param moduleUpForm 实体对象
     * @return ignore
     */
    @ApiOperation("更新系统功能")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid ModuleUpForm moduleUpForm) {
        ModuleEntity entity = JsonUtil.getJsonToBean(moduleUpForm, ModuleEntity.class);
        //判断如果是目录则不能修改类型
        ModuleEntity moduleEntity = moduleService.getInfo(id);
        if (moduleEntity != null && moduleEntity.getType() == 1 && entity.getType() != 1 && moduleService.getList(moduleEntity.getId()).size() > 0) {
            return ActionResult.fail("当前目录存在数据,不能修改类型");
        }
        entity.setId(id);
        AppDataEntity appDataEntity = null;
        if (entity.getUrlAddress() != null) {
            entity.setUrlAddress(entity.getUrlAddress().trim());
            String urlAddress = "";
            appDataEntity = appApi.getData(id);
            if (appDataEntity != null && StringUtil.isNotEmpty(appDataEntity.getObjectData())) {
                AppObjectDataModel objectDataModel = JsonUtil.getJsonToBean(appDataEntity.getObjectData(), AppObjectDataModel.class);
                if (StringUtil.isNotEmpty(objectDataModel.getUrlAddress())) {
                    urlAddress = appDataEntity.getObjectData().replaceAll(objectDataModel.getUrlAddress(), entity.getUrlAddress());
                }
                appDataEntity.setObjectData(urlAddress);
            }
        }
        if (moduleService.isExistByFullName(entity, moduleUpForm.getCategory(), moduleUpForm.getSystemId())) {
            return ActionResult.fail(MsgCode.EXIST001.get());
        }
        if (moduleService.isExistByEnCode(entity, moduleUpForm.getCategory(), moduleUpForm.getSystemId())) {
            return ActionResult.fail(MsgCode.EXIST002.get());
        }
        boolean flag = moduleService.update(id, entity);
        if (!flag) {
            return ActionResult.fail(MsgCode.FA002.get());
        }
        // 修改常用应用数据
        if (appDataEntity != null) {
            appApi.updateData(appDataEntity);
        }
        return ActionResult.success(MsgCode.SU004.get());
    }

    /**
     * 删除系统功能
     *
     * @param id 主键值
     * @return ignore
     */
    @ApiOperation("删除系统功能")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) throws Exception {
        ModuleEntity entity = moduleService.getInfo(id);
        if (entity != null) {
            List<ModuleEntity> list = moduleService.getList().stream().filter(t -> t.getParentId().equals(entity.getId())).collect(Collectors.toList());
            if (list.size() > 0) {
                return ActionResult.fail("删除失败，请先删除子菜单。");
            }
            moduleService.delete(entity);

            UserInfo userInfo = userProvider.get();
            if(!ObjectUtils.isEmpty(userInfo.getTenantId())){
                List<String> roleIds = userInfo.getRoleIds();
                String[] objectIds = roleIds.toArray(new String[roleIds.size()]);
                authorizeService.removeByItemIdAndObjectIdInAndObjectType(entity.getId(), objectIds,"role");
            }

            return ActionResult.success(MsgCode.SU003.get());
        }
        return ActionResult.fail(MsgCode.FA003.get());
    }

    /**
     * 更新菜单状态
     *
     * @param id 主键值
     * @return ignore
     */
    @ApiOperation("更新菜单状态")
    @PostMapping("/{id}/Actions/State")
    public ActionResult upState(@PathVariable("id") String id) {
        ModuleEntity entity = moduleService.getInfo(id);
        if (entity != null) {
            if (entity.getEnabledMark() == null || "1".equals(String.valueOf(entity.getEnabledMark()))) {
                entity.setEnabledMark(0);
            } else {
                entity.setEnabledMark(1);
            }
            moduleService.update(id, entity);
            //清除redis权限
            String cacheKey = cacheKeyUtil.getUserAuthorize() + userProvider.get().getUserId();
            if (redisUtil.exists(cacheKey)) {
                redisUtil.remove(cacheKey);
            }
            return ActionResult.success(MsgCode.SU004.get());
        }
        return ActionResult.fail(MsgCode.FA002.get());
    }

    /**
     * 系统菜单导出功能
     *
     * @param id 接口id
     * @return ignore
     */
    @ApiOperation("导出系统菜单数据")
    @GetMapping("/{id}/Action/Export")
    public ActionResult exportFile(@PathVariable("id") String id) {
        DownloadVO downloadVO = moduleService.exportData(id);
        return ActionResult.success(downloadVO);
    }

    /**
     * 系统菜单导入功能
     *
     * @param multipartFile 文件
     * @return ignore
     */
    @ApiOperation("系统菜单导入功能")
    @PostMapping(value = "/{systemId}/Action/Import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ActionResult importFile(@PathVariable("systemId") String systemId,
                                   @RequestPart("file") MultipartFile multipartFile,
                                   @RequestParam("parentId") String parentId,
                                   @RequestParam("category") String category) throws DataException {
        //判断是否为.bm结尾
        if (FileUtil.existsSuffix(multipartFile, ModuleTypeEnum.SYSTEM_MODULE.getTableName())) {
            return ActionResult.fail(MsgCode.IMP002.get());
        }
        try {
            //读取文件内容
            String fileContent = FileUtil.getFileContent(multipartFile);
            //转model后导入
            ModuleExportModel exportModel = JsonUtil.getJsonToBean(fileContent, ModuleExportModel.class);
            ModuleEntity moduleEntity = exportModel.getModuleEntity();
            if (!category.equals(moduleEntity.getCategory())) {
                return ActionResult.fail("当前导入菜单为" + category.toUpperCase() + "端菜单，请在对应模块下导入！");
            }
            if ("App".equals(moduleEntity.getCategory()) && "-1".equals(parentId)) {
                return ActionResult.fail("请在顶级节点下创建目录后再进行菜单导入");
            }
            // 设置系统id然后重新赋值
            moduleEntity.setSystemId(systemId);
            moduleEntity.setId(null);
            moduleEntity.setParentId(parentId);
            //清空同步菜单记录 避免重复
            moduleEntity.setModuleId(null);
            String enCode = moduleEntity.getEnCode();
            moduleEntity.setEnCode(moduleEntity.getEnCode() + "_" + RandomUtil.getRandomCode());
            if (moduleEntity.getType() == 3) {
                moduleEntity.setUrlAddress(moduleEntity.getUrlAddress().replace(enCode, moduleEntity.getEnCode()));
            }
            if (moduleService.isExistByFullName(moduleEntity, moduleEntity.getCategory(), moduleEntity.getSystemId())
                // 导入编码相同导致前端路由跳转有问题，暂时取消编码验证，直接替换编码
//                    ||
//                    moduleService.isExistByEnCode(moduleEntity, moduleEntity.getCategory(), moduleEntity.getSystemId())
            ) {
                return ActionResult.fail(MsgCode.IMP003.get());
            }
            exportModel.setModuleEntity(moduleEntity);
            boolean isExists = moduleService.importData(exportModel);
            if (isExists) {
                return ActionResult.fail(MsgCode.IMP003.get());
            }
        } catch (Exception e) {
            throw new DataException(MsgCode.IMP004.get());
        }
        return ActionResult.success(MsgCode.IMP001.get());
    }


    /**
     * 列表
     * @return
     */
    @Override
    @GetMapping("/getList")
    public List<ModuleEntity> getList() {
        List<ModuleEntity> list = moduleService.getList();
        return list;
    }

    /**
     * 列表
     * @return
     */
    @Override
    @GetMapping("/getListByTenantId")
    @IgnoreTenant
    public List<ModuleEntity> getListByTenantId(@RequestParam("tenantId") String tenantId) {
        List<ModuleEntity> list = moduleService.getListByTenantId(tenantId);
        return list;
    }

    @Override
    @GetMapping("/getListById/{id}")
    public List<ModuleEntity> getList(@PathVariable("id") String id) {
        List<ModuleEntity> list = moduleService.getList(id);
        return list;
    }

    @Override
    @GetMapping("/getListByModuleId/{ModuleId}")
    public List<ModuleEntity> getModuleList(@PathVariable("ModuleId") String ModuleId){
        return moduleService.getModuleList(ModuleId);
    }

    @Override
    @GetMapping("/getInfoById")
    public ModuleEntity getModuleByList(@RequestParam("ModuleId") String moduleId) {
        return moduleService.getInfo(moduleId);
    }

    @Override
    @PostMapping("/pubulishToSys")
    public Integer pubulish(@RequestBody(required = false) VisualMenuModel visualMenuModel) {
        return pubulishUtil.publishMenu(visualMenuModel);
    }

    @Override
    @PostMapping("/getModuleByIdList")
    public List<ModuleEntity> getModuleByIdList(@RequestParam("objectIdList") List<String> objectIdList) {
        return moduleService.getModuleByIdList(objectIdList);
    }

}

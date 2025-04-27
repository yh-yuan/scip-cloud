package scip.portal.controller;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.druid.support.json.JSONUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.gson.JsonObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.util.ObjectUtils;
import scip.base.entity.DictionaryDataEntity;
import scip.base.entity.ModuleEntity;
import scip.base.entity.SystemEntity;
import scip.base.model.VisualFunctionModel;
import scip.base.model.monitor.SystemModel;
import scip.base.vo.DownloadVO;
import scip.base.vo.ListVO;
import scip.base.vo.PaginationVO;
import scip.emnus.ExportModelTypeEnum;
import scip.constant.FileTypeConstant;
import scip.emnus.ModuleTypeEnum;
import scip.file.FileApi;
import scip.model.ExportModel;
import scip.permission.service.AuthorizeService;
import scip.portal.PortalApi;
import scip.base.*;
import scip.permission.AuthorizeApi;
import scip.permission.UserApi;
import scip.permission.entity.AuthorizeEntity;
import scip.permission.entity.UserEntity;
import scip.portal.entity.PortalEntity;
import scip.portal.model.*;
import scip.portal.service.PortalService;
import scip.util.*;
import scip.util.enums.DictionaryDataEnum;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.TreeDotUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 可视化门户
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Slf4j
@RestController
@Api(tags = "可视化门户", value = "Portal")
@RequestMapping("/Portal")
public class PortalController implements PortalApi {

    @Autowired
    private UserApi usersApi;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private PortalService portalService;
    @Autowired
    private AuthorizeApi authorizeApi;
    @Autowired
    private CacheKeyUtil cacheKeyUtil;
    @Autowired
    private DictionaryDataApi dictionaryDataApi;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private FileApi fileApi;
    @Autowired
    private ModuleApi moduleApi;
    @Autowired
    private SystemApi systemApi;
    @Autowired
    private AuthorizeService authorizeService;


    @GetMapping
    public ActionResult list(PortalPagination portalPagination) {
        List<PortalEntity> data = portalService.getList(portalPagination);
        List<String> userId = data.stream().map(t -> t.getCreatorUser()).collect(Collectors.toList());
        List<String> lastUserId = data.stream().map(t -> t.getLastModifyUser()).collect(Collectors.toList());
        List<UserEntity> userEntities = usersApi.getUserName(userId);
        List<UserEntity> lastUserIdEntities = usersApi.getUserName(lastUserId);
        List<DictionaryDataEntity> dictionList = dictionaryDataApi.getListByTypeDataCode(DictionaryDataEnum.VISUALDEV_PORTAL.getDictionaryTypeId()).getData();
        List<VisualFunctionModel> modelAll = new LinkedList<>();
        for (PortalEntity entity : data) {
            VisualFunctionModel model = JsonUtil.getJsonToBean(entity, VisualFunctionModel.class);
            DictionaryDataEntity dataEntity = dictionList.stream().filter(t -> t.getId().equals(entity.getCategory())).findFirst().orElse(null);
            if (dataEntity != null) {
                model.setCategory(dataEntity.getFullName());
                UserEntity creatorUser = userEntities.stream().filter(t -> t.getId().equals(model.getCreatorUser())).findFirst().orElse(null);
                if (creatorUser != null) {
                    model.setCreatorUser(creatorUser.getRealName() + "/" + creatorUser.getAccount());
                } else {
                    model.setCreatorUser("");
                }
                UserEntity lastmodifyuser = lastUserIdEntities.stream().filter(t -> t.getId().equals(model.getLastModifyUser())).findFirst().orElse(null);
                if (lastmodifyuser != null) {
                    model.setLastModifyUser(lastmodifyuser.getRealName() + "/" + lastmodifyuser.getAccount());
                } else {
                    model.setLastModifyUser("");
                }
                if (Objects.isNull(model.getSortCode())){
                    model.setSortCode(0L);
                }
                modelAll.add(model);
            }
        }
        modelAll= modelAll.stream().sorted(Comparator.comparing(VisualFunctionModel::getSortCode)).collect(Collectors.toList());
        PaginationVO paginationVO = JsonUtil.getJsonToBean(portalPagination, PaginationVO.class);
        return ActionResult.page(modelAll, paginationVO);
    }

    @GetMapping("/Selector")
    public ActionResult listSelcet(String type) {
        List<PortalSelectModel> modelList = portalService.getList(type);
        List<SumTree<PortalSelectModel>> sumTrees = TreeDotUtils.convertListToTreeDot(modelList);
        List<PortalSelectVO> listVO = JsonUtil.getJsonToList(sumTrees, PortalSelectVO.class);
        ListVO<PortalSelectVO> treeVo = new ListVO<>();
        treeVo.setList(listVO);
        return ActionResult.success(treeVo);
    }


    @GetMapping("/{id}")
    public ActionResult info(@PathVariable("id") String id) {
        PortalEntity entity = portalService.getInfo(id);
        changeEntityFormData(entity);
        PortalInfoVO vo = JsonUtil.getJsonToBean(JsonUtilEx.getObjectToStringDateFormat(entity, "yyyy-MM-dd HH:mm:ss"), PortalInfoVO.class);

        return ActionResult.success(vo);
    }

    @GetMapping("/{id}/auth")
    public ActionResult infoAuth(@PathVariable("id") String id) {
        UserInfo userInfo = userProvider.get();
        if ((userInfo != null && userInfo.getRoleIds() != null)) {
            for (String roleId : userInfo.getRoleIds()) {
                if (StringUtil.isNotEmpty(roleId)) {
                    List<AuthorizeEntity> authorizeEntityList = authorizeApi.getListByObjectId(roleId).stream().filter(t -> "portal".equals(t.getItemType())).collect(Collectors.toList());
                    for (AuthorizeEntity authorizeEntity : authorizeEntityList) {
                        if (id.equals(authorizeEntity.getItemId())) {
                            PortalEntity entity = portalService.getInfo(id);
                            if (entity == null || entity.getEnabledMark() == 0) {
                                return ActionResult.success(new PortalInfoAuthVO());
                            } else {
                                this.changeEntityFormData(entity);
                            }
                            PortalInfoAuthVO vo = JsonUtil.getJsonToBean(JsonUtilEx.getObjectToStringDateFormat(entity, "yyyy-MM-dd HH:mm:ss"), PortalInfoAuthVO.class);
                            return ActionResult.success(vo);
                        }
                    }
                }
            }
        }
        if (userInfo.getIsAdministrator() == true) {
            PortalEntity entity = portalService.getInfo(id);
            if (entity == null || entity.getEnabledMark() == 0) {
                return ActionResult.success(new PortalInfoAuthVO());
            } else {
               this.changeEntityFormData(entity);
            }
            PortalInfoAuthVO vo = JsonUtil.getJsonToBean(JsonUtilEx.getObjectToStringDateFormat(entity, "yyyy-MM-dd HH:mm:ss"), PortalInfoAuthVO.class);
            return ActionResult.success(vo);
        }
        return ActionResult.fail("您没有此门户使用权限，请重新设置");
    }
    public void changeEntityFormData(PortalEntity entity){
        List<ModuleEntity> moduleList = moduleApi.getList();
        JSONArray newLayout = new JSONArray();
        String formData = entity.getFormData();
        JSONArray jsonArray = new JSONArray();
        JSONObject formDataObj = new JSONObject();
        if (!StringUtil.isEmpty(formData)){
            formDataObj = JSONUtil.parseObj(formData);
            String layout = formDataObj.get("layout")+"";
            jsonArray = new JSONArray(layout);
        }

        for(Object item: jsonArray){ //门户布局
            Map map = (Map) item;
            if(!ObjectUtils.isEmpty(map.get("list"))){
                List<Object> newList = new ArrayList<>();
                List<Map> objectList = (List) map.get("list"); //常用功能
                map.remove("list"); //先赋值后移除list数据
                List<SystemEntity> systemLists = systemApi.getList(null, false);
                for(Map row: objectList){
                    List<ModuleEntity> moduleEntityList = moduleList.stream().filter(v->v.getId().equals(row.get("id"))).collect(Collectors.toList());
                    if(moduleEntityList.size()>0){
                        ModuleEntity moduleEntity = moduleEntityList.get(0);
                        Map moduleRow = new HashMap();
                        moduleRow.put("fullName",moduleEntity.getFullName());
                        moduleRow.put("id",moduleEntity.getId());
                        moduleRow.put("urlAddress",moduleEntity.getUrlAddress());
                        moduleRow.put("type",moduleEntity.getType());
                        moduleRow.put("propertyJson",moduleEntity.getPropertyJson());
                        moduleRow.put("linkTarget",moduleEntity.getLinkTarget());
                        moduleRow.put("enCode",moduleEntity.getEnCode());
                        moduleRow.put("icon",moduleEntity.getIcon());
                        JSONObject json = JSONUtil.parseObj(moduleEntity.getPropertyJson());
                        if(ObjectUtils.isEmpty(json) || ObjectUtils.isEmpty(json.get("iconBackgroundColor"))){
                            moduleRow.put("iconBackgroundColor","");
                        }else{
                            moduleRow.put("iconBackgroundColor",json.get("iconBackgroundColor"));
                        }
                        newList.add(moduleRow);
                    }
                    List<SystemEntity> systemEntityList = systemLists.stream().filter(v->v.getId().equals(row.get("id"))).collect(Collectors.toList());
                    if(systemEntityList.size()>0){
                        SystemEntity systemEntity = systemEntityList.get(0);
                        Map systemRow = new HashMap();
                        systemRow.put("fullName",systemEntity.getFullName());
                        systemRow.put("id",systemEntity.getId());
                        systemRow.put("urlAddress",systemEntity.getUrlAddress());
                        systemRow.put("type",0); //外链
                        systemRow.put("propertyJson",systemEntity.getPropertyJson());
//                        systemRow.put("linkTarget","_blank"); //不传
                        systemRow.put("enCode",systemEntity.getEnCode());
                        systemRow.put("icon",systemEntity.getIcon());
                        JSONObject json = JSONUtil.parseObj(systemEntity.getPropertyJson());
                        if(ObjectUtils.isEmpty(json) || ObjectUtils.isEmpty(json.get("iconBackgroundColor"))){
                            systemRow.put("iconBackgroundColor","");
                        }else{
                            systemRow.put("iconBackgroundColor",json.get("iconBackgroundColor"));
                        }
                        newList.add(systemRow);
                    }
                    if(moduleEntityList.size()==0 && systemEntityList.size()==0){
                        newList.add(row);
                    }
                }
                map.put("list",newList);
            }
            newLayout.add(map);
        }
        formDataObj.set("layout",newLayout);
        entity.setFormData(formDataObj+"");
    }


    @GetMapping("/Delete/{id}")
    @Transactional
    public ActionResult delete(@PathVariable("id") String id) {
        PortalEntity entity = portalService.getInfo(id);
        if (entity != null) {
            portalService.delete(entity);
//            QueryWrapper<AuthorizeEntity> queryWrapper = new QueryWrapper();
//            queryWrapper.lambda().eq(AuthorizeEntity::getItemId, id);
//            queryWrapper.lambda().eq(AuthorizeEntity::getItemType, "portal");
//            authorizeApi.remove(queryWrapper);
//            AuthorizeEntity authorizeEntity = new AuthorizeEntity();
//            authorizeEntity.setItemId(id);
//            authorizeEntity.setItemType("portal");
//            authorizeService.removeById(authorizeEntity);

            LambdaQueryWrapper<AuthorizeEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(AuthorizeEntity::getItemId, id);
            lambdaQueryWrapper.eq(AuthorizeEntity::getItemType, "portal");
            authorizeService.getBaseMapper().delete(lambdaQueryWrapper);
        }
        return ActionResult.success("删除成功");
    }

    @PostMapping()
    @Transactional
    public ActionResult create(@RequestBody @Valid PortalCrForm portalCrForm) {
        PortalEntity entity = JsonUtil.getJsonToBean(portalCrForm, PortalEntity.class);
        entity.setId(RandomUtil.uuId());
        portalService.create(entity);
        return ActionResult.success("新建成功");
    }

    /**
     * 复制功能
     *
     * @param id
     * @return
     */
    @ApiOperation("复制功能")
    @PostMapping("/{id}/Actions/Copy")
    public ActionResult copyInfo(@PathVariable("id") String id) {
        PortalEntity entity = portalService.getInfo(id);
        entity.setEnabledMark(0);
        String copyNum = UUID.randomUUID().toString().substring(0, 5);
        entity.setFullName(entity.getFullName() + ".副本" + copyNum);
        entity.setLastModifyTime(null);
        entity.setLastModifyUser(null);
        entity.setId(RandomUtil.uuId());
        entity.setEnCode(entity.getEnCode() + copyNum);
        PortalEntity entity1 = JsonUtil.getJsonToBean(entity, PortalEntity.class);
        if (entity1.getEnCode().length()>50 || entity1.getFullName().length()>50){
            return ActionResult.fail("已到达该模板复制上限，请复制源模板");
        }
        portalService.create(entity1);
        return ActionResult.success("复制成功");
    }


    @PostMapping("/Update/{id}")
    @Transactional
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid PortalUpForm portalUpForm) {
        PortalEntity entity = JsonUtil.getJsonToBean(portalUpForm, PortalEntity.class);
        boolean flag = portalService.update(id, entity);
        if (flag == false) {
            return ActionResult.fail("更新失败，数据不存在");
        }
        return ActionResult.success("更新成功");

    }

    /**
     * 门户权限列表
     *
     * @param id 对象主键
     * @return
     */
    @Transactional
    @ApiOperation("设置默认门户")
    @PostMapping("/{id}/Actions/SetDefault")
    public ActionResult SetDefault(@PathVariable("id") String id) {
        UserEntity userEntity = usersApi.getInfoById(UserProvider.getLoginUserId());
        if (userEntity != null) {
            userEntity.setPortalId(id);
            usersApi.updateUserById(userEntity);
            String catchKey = cacheKeyUtil.getAllUser();
            if (redisUtil.exists(catchKey)) {
                redisUtil.remove(catchKey);
            }
        } else {
            return ActionResult.fail("设置失败，用户不存在");
        }
        return ActionResult.success("设置成功");
    }

    @ApiOperation("门户导出")
    @PostMapping("/{modelId}/Actions/ExportData")
    public ActionResult exportFunction(@PathVariable("modelId") String modelId){
        PortalEntity entity = portalService.getInfo(modelId);
        if (entity!=null){
            PortalExportDataVo vo =new PortalExportDataVo();
            BeanUtils.copyProperties(entity,vo);
            vo.setModelType(ExportModelTypeEnum.Portal.getMessage());
            DownloadVO downloadVO=fileApi.exportFile(new ExportModel(vo,fileApi.getPath(FileTypeConstant.TEMPORARY),UserProvider.getToken(), entity.getFullName(), ModuleTypeEnum.VISUAL_PORTAL.getTableName()));
            return ActionResult.success(downloadVO);
        }else{
            return ActionResult.success("并无该条数据");
        }
    }

    @ApiOperation("门户导入")
    @PostMapping(value = "/Model/Actions/ImportData", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ActionResult importFunction(@RequestPart("file") MultipartFile multipartFile){
        //判断是否为.json结尾
        if (FileUtil.existsSuffix(multipartFile, ModuleTypeEnum.VISUAL_PORTAL.getTableName())){
            return ActionResult.fail("导入文件格式错误");
        }
        //获取文件内容
        String fileContent = FileUtil.getFileContent(multipartFile);
        PortalExportDataVo vo = JsonUtil.getJsonToBean(fileContent,PortalExportDataVo.class);
        if (vo.getModelType()==null||!vo.getModelType().equals(ExportModelTypeEnum.Portal.getMessage())){
            return ActionResult.fail("请导入对应功能的json文件");
        }
        String modelId =vo.getId();
        if (StringUtil.isNotEmpty(modelId)){
            PortalEntity portalEntity = portalService.getInfo(modelId);
            if (portalEntity!=null){
                return ActionResult.fail("已存在相同功能");
            }
        }
        PortalEntity entity=JsonUtil.getJsonToBean(fileContent,PortalEntity.class);
        portalService.create(entity);
        return ActionResult.success("导入成功");
    }

    @Override
    @GetMapping("/getList/{type}")
    public List<PortalSelectModel> getList(@PathVariable("type") String type) {
        return portalService.getList(type);
    }
}

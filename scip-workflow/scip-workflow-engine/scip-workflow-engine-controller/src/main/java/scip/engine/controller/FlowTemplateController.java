package scip.engine.controller;

import cn.hutool.core.util.ObjectUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.engine.entity.FlowEngineVisibleEntity;
import scip.engine.entity.FlowTaskEntity;
import scip.engine.entity.FlowTemplateEntity;
import scip.engine.entity.FlowTemplateJsonEntity;
import scip.engine.model.flowbefore.FlowTemplateAllModel;
import scip.engine.model.flowdelegate.FlowDelegateStartPagination;
import scip.engine.model.flowengine.FlowPagination;
import scip.engine.model.flowengine.PaginationFlowEngine;
import scip.engine.model.flowengine.shuntjson.childnode.ChildNode;
import scip.engine.model.flowtask.FlowAssistModel;
import scip.engine.model.flowtemplate.*;
import scip.engine.model.flowtemplatejson.FlowTemplateJsonListVO;
import scip.engine.model.flowtemplatejson.FlowTemplateJsonPage;
import scip.engine.service.FlowEngineVisibleService;
import scip.engine.service.FlowTaskService;
import scip.engine.service.FlowTemplateJsonService;
import scip.engine.service.FlowTemplateService;
import scip.engine.util.FlowTaskUtil;
import scip.engine.util.ServiceAllUtil;
import scip.base.ActionResult;
import scip.base.UserInfo;
import scip.base.entity.DictionaryDataEntity;
import scip.base.vo.DownloadVO;
import scip.base.vo.ListVO;
import scip.base.vo.PaginationVO;
import scip.config.ConfigValueUtil;
import scip.constant.FileTypeConstant;
import scip.constant.MsgCode;
import scip.emnus.ModuleTypeEnum;
import scip.entity.FlowFormEntity;
import scip.exception.WorkFlowException;
import scip.file.FileApi;
import scip.model.ExportModel;
import scip.model.form.FlowFormVo;
import scip.permission.entity.UserEntity;
import scip.util.FileUtil;
import scip.util.JsonUtil;
import scip.util.UserProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Api(tags = "流程模板", value = "template")
@RestController
@RequestMapping("/Engine/flowTemplate")
public class FlowTemplateController {

    @Autowired
    private FlowTemplateService flowTemplateService;
    @Autowired
    private FlowTemplateJsonService flowTemplateJsonService;
    @Autowired
    private FlowEngineVisibleService flowEngineVisibleService;
    @Autowired
    private FileApi fileApi;
    @Autowired
    private FlowTaskUtil flowTaskUtil;
    @Autowired
    private ServiceAllUtil serviceUtil;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private FlowTaskService flowTaskService;
    @Autowired
    private UserProvider userProvider;

    /**
     * 获取流程设计列表
     *
     * @return
     */
    @ApiOperation("获取流程引擎列表")
    @GetMapping
    public ActionResult list(FlowPagination pagination) {
        List<FlowTemplateEntity> list = flowTemplateService.getPageList(pagination);
        List<DictionaryDataEntity> dictionList = serviceUtil.getDictionName(list.stream().map(FlowTemplateEntity::getCategory).collect(Collectors.toList()));
        List<FlowTemplateJsonEntity> templateJsonList = flowTemplateJsonService.getTemplateList(list.stream().map(FlowTemplateEntity::getId).collect(Collectors.toList())).stream().filter(t -> t.getEnabledMark() == 1).collect(Collectors.toList());
        List<UserEntity> userList = serviceUtil.getUserName(templateJsonList.stream().map(FlowTemplateJsonEntity::getCreatorUserId).collect(Collectors.toList()));
        List<FlowPageListVO> listVO = JsonUtil.getJsonToList(list, FlowPageListVO.class);
        UserInfo userInfo = userProvider.get();
        for (FlowPageListVO vo : listVO) {
            DictionaryDataEntity dataEntity = dictionList.stream().filter(t -> t.getId().equals(vo.getCategory())).findFirst().orElse(null);
            vo.setCategory(dataEntity != null ? dataEntity.getFullName() : "");
            FlowTemplateJsonEntity templateJsonEntity = templateJsonList.stream().filter(t -> t.getTemplateId().equals(vo.getId())).findFirst().orElse(null);
            String createUserId = templateJsonEntity != null ? templateJsonEntity.getCreatorUserId() : null;
            vo.setVisibleType(templateJsonEntity != null ? templateJsonEntity.getVisibleType() : null);
            vo.setVersion(templateJsonEntity != null ? templateJsonEntity.getVersion() : null);
            UserEntity userEntity = userList.stream().filter(t -> t.getId().equals(createUserId)).findFirst().orElse(null);
            if (userInfo.getIsAdministrator() || userEntity != null || userInfo.getUserId().equals(userEntity.getId())) {//管理员和创建人展示管理按键，协管不展示
                vo.setHasAssistBtn(1);
            }
            vo.setCreatorUser(userEntity != null ? userEntity.getRealName() + "/" + userEntity.getAccount() : "");
        }
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        return ActionResult.page(listVO, paginationVO);
    }

    /**
     * 获取流程设计列表
     *
     * @return
     */
    @ApiOperation("流程引擎下拉框")
    @GetMapping("/Selector")
    public ActionResult listSelect() {
        PaginationFlowEngine pagination = new PaginationFlowEngine();
        pagination.setEnabledMark(1);
        pagination.setType(0);
        List<FlowTemplateListVO> treeList = flowTemplateService.getTreeList(pagination, true);
        ListVO vo = new ListVO();
        vo.setList(treeList);
        return ActionResult.success(vo);
    }

    /**
     * 可见引擎下拉框
     *
     * @return
     */
    @ApiOperation("可见引擎下拉框")
    @GetMapping("/ListAll")
    public ActionResult listAll() {
        PaginationFlowEngine pagination = new PaginationFlowEngine();
        List<FlowTemplateListVO> treeList = flowTemplateService.getTreeList(pagination, false);
        ListVO vo = new ListVO();
        vo.setList(treeList);
        return ActionResult.success(vo);
    }

    /**
     * 可见的流程引擎列表
     *
     * @return
     */
    @ApiOperation("可见的流程引擎列表")
    @GetMapping("/PageListAll")
    public ActionResult listAll(FlowPagination pagination) {
        List<FlowTemplateEntity> list = flowTemplateService.getListAll(pagination, true);
        List<String> templateList = list.stream().map(FlowTemplateEntity::getId).collect(Collectors.toList());
        List<FlowTemplateJsonEntity> templateJsonList = flowTemplateJsonService.getMainList(templateList);
        for (FlowTemplateEntity template : list) {
            FlowTemplateJsonEntity templateJsonEntity = templateJsonList.stream().filter(t -> t.getTemplateId().equals(template.getId())).findFirst().orElse(null);
            template.setId(templateJsonEntity != null ? templateJsonEntity.getId() : template.getId());
        }
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        List<FlowPageListVO> listVO = JsonUtil.getJsonToList(list, FlowPageListVO.class);
        return ActionResult.page(listVO, paginationVO);
    }

    /**
     * 获取流程引擎信息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取流程引擎信息")
    @GetMapping("/{id}")
    public ActionResult info(@PathVariable("id") String id) throws WorkFlowException {
        FlowTemplateEntity flowEntity = flowTemplateService.getInfo(id);
        FlowTemplateJsonEntity template = flowTemplateJsonService.getIsMain(id);
        FlowTemplateInfoVO vo = JsonUtil.getJsonToBean(flowEntity, FlowTemplateInfoVO.class);
        vo.setFlowTemplateJson(template.getFlowTemplateJson());
        vo.setTempId(template.getId());
        return ActionResult.success(vo);
    }

    /**
     * 新建流程设计
     *
     * @return
     */
    @ApiOperation("新建流程引擎")
    @PostMapping
    public ActionResult create(@RequestBody @Valid FlowTemplateCrForm form) throws WorkFlowException {
        FlowTemplateEntity FlowTemplateEntity = JsonUtil.getJsonToBean(form, scip.engine.entity.FlowTemplateEntity.class);
        if (flowTemplateService.isExistByFullName(FlowTemplateEntity.getFullName(), FlowTemplateEntity.getId())) {
            return ActionResult.fail("流程名称不能重复");
        }
        if (flowTemplateService.isExistByEnCode(FlowTemplateEntity.getEnCode(), FlowTemplateEntity.getId())) {
            return ActionResult.fail("流程编码不能重复");
        }
        FlowTemplateJsonEntity templateJsonEntity = new FlowTemplateJsonEntity();
        templateJsonEntity.setFlowTemplateJson(form.getFlowTemplateJson());
        flowTemplateService.create(FlowTemplateEntity, templateJsonEntity);
        List<String> sendConfigIdList = flowTemplateJsonService.sendMsgConfigList(templateJsonEntity);
        if (sendConfigIdList != null && sendConfigIdList.size() > 0) {
            serviceUtil.updateSendConfigUsed(templateJsonEntity.getId(), sendConfigIdList);
        }
        return ActionResult.success(MsgCode.SU001.get());
    }

    /**
     * 更新流程设计
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("更新流程引擎")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid FlowTemplatUprForm form) throws WorkFlowException {
        FlowTemplateEntity FlowTemplateEntity = JsonUtil.getJsonToBean(form, scip.engine.entity.FlowTemplateEntity.class);
        if (flowTemplateService.isExistByFullName(form.getFullName(), id)) {
            return ActionResult.fail("流程名称不能重复");
        }
        if (flowTemplateService.isExistByEnCode(form.getEnCode(), id)) {
            return ActionResult.fail("流程编码不能重复");
        }
        FlowTemplateJsonEntity template = flowTemplateJsonService.getIsMain(id);
        FlowTemplateJsonEntity templateJsonEntity = new FlowTemplateJsonEntity();
        templateJsonEntity.setFlowTemplateJson(form.getFlowTemplateJson());
        templateJsonEntity.setId(template.getId());
        FlowTemplatVO vo = flowTemplateService.updateVisible(id, FlowTemplateEntity, templateJsonEntity);
        List<String> sendConfigIdList = flowTemplateJsonService.sendMsgConfigList(templateJsonEntity);
        if (sendConfigIdList != null && sendConfigIdList.size() > 0) {
            serviceUtil.updateSendConfigUsed(templateJsonEntity.getId(), sendConfigIdList);
        }
        return ActionResult.success(MsgCode.SU004.get(), vo);
    }

    /**
     * 删除流程设计
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("删除流程引擎")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) throws WorkFlowException {
        FlowTemplateEntity entity = flowTemplateService.getInfo(id);
        flowTemplateService.delete(entity);
        return ActionResult.success(MsgCode.SU003.get());
    }

    /**
     * 复制流程表单
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("复制流程表单")
    @PostMapping("/{id}/Actions/Copy")
    public ActionResult copy(@PathVariable("id") String id) throws WorkFlowException {
        FlowTemplateEntity flowtemplate = flowTemplateService.getInfo(id);
        if (flowtemplate != null) {
//            if (flowtemplate.getType() == 1) {
//                throw new WorkFlowException(MsgCode.WF127.get());
//            }
            String copyNum = UUID.randomUUID().toString().substring(0, 5);
            flowtemplate.setFullName(flowtemplate.getFullName() + ".副本" + copyNum);
            flowtemplate.setEnCode(flowtemplate.getEnCode() + copyNum);
            flowtemplate.setId(null);
            FlowTemplateJsonEntity templateJson = flowTemplateJsonService.getIsMain(id);
            templateJson.setEnabledMark(0);
            flowTemplateService.copy(flowtemplate, templateJson);
            List<String> sendConfigIdList = flowTemplateJsonService.sendMsgConfigList(templateJson);
            if (sendConfigIdList != null && sendConfigIdList.size() > 0) {
                serviceUtil.updateSendConfigUsed(templateJson.getId(), sendConfigIdList);
            }
            return ActionResult.success(MsgCode.SU007.get());
        }
        return ActionResult.fail(MsgCode.FA004.get());
    }

    /**
     * 流程表单状态
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("更新流程表单状态")
    @PostMapping("/{id}/Actions/State")
    public ActionResult state(@PathVariable("id") String id) throws WorkFlowException {
        FlowTemplateEntity entity = flowTemplateService.getInfo(id);
        if (entity != null) {
            entity.setEnabledMark("1".equals(String.valueOf(entity.getEnabledMark())) ? 0 : 1);
            flowTemplateService.update(id, entity);
            return ActionResult.success(MsgCode.SU004.get());
        }
        return ActionResult.fail(MsgCode.FA002.get());
    }

    /**
     * 发布流程引擎
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("发布流程设计")
    @PostMapping("/Release/{id}")
    public ActionResult release(@PathVariable("id") String id) throws WorkFlowException {
        FlowTemplateEntity entity = flowTemplateService.getInfo(id);
        if (entity != null) {
            entity.setEnabledMark(1);
            flowTemplateService.update(id, entity);
            return ActionResult.success(MsgCode.WF131.get());
        }
        return ActionResult.fail(MsgCode.FA011.get());
    }

    /**
     * 停止流程引擎
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("停止流程设计")
    @PostMapping("/Stop/{id}")
    public ActionResult stop(@PathVariable("id") String id) throws WorkFlowException {
        FlowTemplateEntity entity = flowTemplateService.getInfo(id);
        if (entity != null) {
            entity.setEnabledMark(0);
            flowTemplateService.update(id, entity);
            return ActionResult.success(MsgCode.WF130.get());
        }
        return ActionResult.fail(MsgCode.FA008.get());
    }

    /**
     * 工作流导出
     *
     * @param id 主键值
     * @return
     * @throws WorkFlowException
     */
    @ApiOperation("工作流导出")
    @GetMapping("/{id}/Actions/ExportData")
    public ActionResult exportData(@PathVariable("id") String id) throws WorkFlowException {
        FlowExportModel model = flowTemplateService.exportData(id);
        ExportModel exportModel = new ExportModel(model, fileApi.getPath(FileTypeConstant.TEMPORARY), UserProvider.getToken(), model.getTemplateEntity().getFullName(), ModuleTypeEnum.FLOW_FLOWENGINE.getTableName());
        DownloadVO downloadVO = fileApi.exportFile(exportModel);
        return ActionResult.success(downloadVO);
    }

    /**
     * 工作流导入
     *
     * @param multipartFile 文件
     * @return
     * @throws WorkFlowException
     */
    @ApiOperation("工作流导入")
    @PostMapping(value = "/Actions/ImportData", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ActionResult ImportData(@RequestPart("file") MultipartFile multipartFile) throws WorkFlowException {
        //判断是否为.json结尾
        if (FileUtil.existsSuffix(multipartFile, ModuleTypeEnum.FLOW_FLOWENGINE.getTableName())) {
            return ActionResult.fail(MsgCode.IMP002.get());
        }
        //获取文件内容
        String fileContent = FileUtil.getFileContent(multipartFile);
        FlowExportModel vo = JsonUtil.getJsonToBean(fileContent, FlowExportModel.class);
        if (ObjectUtil.isEmpty(vo.getTemplateEntity())) {
            return ActionResult.fail("导入数据格式不正确");
        }
        flowTemplateService.ImportData(vo.getTemplateEntity(), vo.getTemplateJsonEntity(), vo.getVisibleList());
        List<String> sendConfigIdList = flowTemplateJsonService.sendMsgConfigList(vo.getTemplateJsonEntity());
        if (sendConfigIdList != null && sendConfigIdList.size() > 0) {
            serviceUtil.updateSendConfigUsed(vo.getTemplateJsonEntity().getId(), sendConfigIdList);
        }
        return ActionResult.success(MsgCode.IMP001.get());
    }

    /**
     * 流程版本列表
     *
     * @return
     */
    @ApiOperation("流程版本列表")
    @GetMapping("{id}/FlowJsonList")
    public ActionResult list(@PathVariable("id") String id, FlowTemplateJsonPage pagination) {
        List<FlowTemplateJsonEntity> list = flowTemplateJsonService.getListPage(pagination);
        List<String> createId = list.stream().map(FlowTemplateJsonEntity::getCreatorUserId).collect(Collectors.toList());
        List<UserEntity> userName = serviceUtil.getUserName(createId);
        List<FlowTemplateJsonListVO> listVO = JsonUtil.getJsonToList(list, FlowTemplateJsonListVO.class);
        for (FlowTemplateJsonListVO templateJson : listVO) {
            UserEntity entity = userName.stream().filter(t -> t.getId().equals(templateJson.getCreatorUserId())).findFirst().orElse(null);
            templateJson.setCreatorUser(entity != null ? entity.getRealName() + "/" + entity.getAccount() : "");
        }
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        return ActionResult.page(listVO, paginationVO);
    }

    /**
     * 设置主版本
     *
     * @return
     */
    @ApiOperation("设置主版本")
    @PostMapping("{id}/MainVersion")
    public ActionResult mainVersion(@PathVariable("id") String id) throws WorkFlowException {
        flowTemplateJsonService.templateJsonMajor(id);
        return ActionResult.success("修改成功");
    }

    /**
     * 删除版本
     *
     * @return
     */
    @ApiOperation("删除版本")
    @GetMapping("{id}/FlowJson")
    public ActionResult flowJson(@PathVariable("id") String id) throws WorkFlowException {
        FlowTemplateJsonEntity entity = flowTemplateJsonService.getInfo(id);
        List<FlowTaskEntity> flowTaskList = flowTaskService.getFlowList(entity.getId());
        if (flowTaskList.size() > 0) {
            throw new WorkFlowException("该版本内有工单任务流转，无法删除！");
        }
        List<String> sendConfigIdList = flowTemplateJsonService.sendMsgConfigList(entity);
        if (sendConfigIdList != null && sendConfigIdList.size() > 0) {
            serviceUtil.updateSendConfigUsed(entity.getId(), sendConfigIdList);
        }
        flowTemplateJsonService.deleteFormFlowId(entity);
        return ActionResult.success(MsgCode.SU003.get());
    }

    /**
     * 子流程表单信息
     *
     * @return
     */
    @ApiOperation("子流程表单信息")
    @GetMapping("{id}/FormInfo")
    public ActionResult formInfo(@PathVariable("id") String id) throws WorkFlowException {
        FlowTemplateJsonEntity info = flowTemplateJsonService.getInfo(id);
        ChildNode childNode = JsonUtil.getJsonToBean(info.getFlowTemplateJson(), ChildNode.class);
        String formId = childNode.getProperties().getFormId();
        FlowFormEntity entity = serviceUtil.getForm(formId);
        FlowFormVo vo = JsonUtil.getJsonToBean(entity, FlowFormVo.class);
        return ActionResult.success(vo);
    }

    /**
     * 流程协管
     *
     * @return
     */
    @ApiOperation("流程协管")
    @PostMapping("/assist")
    public ActionResult assist(@RequestBody FlowAssistModel assistModel) {
        flowEngineVisibleService.assistList(assistModel);
        return ActionResult.success("保存成功");
    }


    /**
     * 委托可选全部流程
     *
     * @return
     */
    @ApiOperation("委托可选全部流程")
    @GetMapping("/getflowAll")
    public ActionResult getflowAll(FlowDelegateStartPagination pagination) {
        List<FlowTemplateEntity> listByFlowIds = flowTemplateService.getListByFlowIds(pagination, null, true, true, null);
        List<FlowPageListVO> listVO = JsonUtil.getJsonToList(listByFlowIds, FlowPageListVO.class);
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        return ActionResult.page(listVO, paginationVO);
    }

    /**
     * 委托流程选择展示
     *
     * @return
     */
    @ApiOperation("委托流程选择展示")
    @PostMapping("/getflowList")
    public ActionResult getflowList(@RequestBody List<String> flowIds) {
        List<FlowTemplateEntity> listByFlowIds = flowTemplateService.getListByFlowIds(new FlowDelegateStartPagination(), flowIds, false, false, null);
        List<FlowPageListVO> listVO = JsonUtil.getJsonToList(listByFlowIds, FlowPageListVO.class);
        return ActionResult.success("获取成功", listVO);
    }

    /**
     * 委托流程选择展示
     *
     * @return
     */
    @ApiOperation("获取协管")
    @GetMapping("/{id}/assistList")
    public ActionResult getAssistList(@PathVariable("id") String id) {
        List<String> tempId = new ArrayList() {{
            add(id);
        }};
        List<FlowEngineVisibleEntity> assistListAll = flowEngineVisibleService.getList(tempId);
        List<String> assistList = new ArrayList<>();
        for (FlowEngineVisibleEntity entity : assistListAll) {
            assistList.add(entity.getOperatorId() + "--" + entity.getOperatorType());
        }
        ListVO vo = new ListVO();
        vo.setList(assistList);
        return ActionResult.success(vo);
    }

    /**
     * 获取引擎id
     *
     * @return
     */
    @ApiOperation("获取引擎id")
    @GetMapping("/getFlowIdByCode/{code}")
    public ActionResult getFlowIdByCode(@PathVariable("code") String code) throws WorkFlowException {
        FlowTemplateEntity entity = flowTemplateService.getFlowIdByCode(code);
        FlowTemplateAllModel template = flowTaskUtil.template(entity.getId());
        FlowTemplateJsonEntity templateJson = template.getTemplateJson();
        return ActionResult.success("获取成功", templateJson.getId());
    }

}

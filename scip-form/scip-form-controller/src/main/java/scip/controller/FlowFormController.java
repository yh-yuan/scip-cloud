package scip.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.vo.DownloadVO;
import scip.base.vo.PaginationVO;
import scip.config.ConfigValueUtil;
import scip.constant.FileTypeConstant;
import scip.constant.MsgCode;
import scip.emnus.ModuleTypeEnum;
import scip.entity.FlowFormEntity;
import scip.entity.FlowFormRelationEntity;
import scip.exception.WorkFlowException;
import scip.file.FileApi;
import scip.form.FlowFormApi;
import scip.model.ExportModel;
import scip.model.flow.FlowTempInfoModel;
import scip.model.form.*;
import scip.model.form.FormDraftJsonModel;
import scip.model.visualJson.FieLdsModel;
import scip.model.visualJson.FormCloumnUtil;
import scip.model.visualJson.FormDataModel;
import scip.model.visualJson.TableModel;
import scip.model.visualJson.analysis.RecursionForm;
import scip.permission.UserApi;
import scip.permission.model.user.UserInfoVO;
import scip.service.FlowFormRelationService;
import scip.service.FlowFormService;
import scip.util.FileUtil;
import scip.util.JsonUtil;
import scip.util.StringUtil;
import scip.util.UserProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Api(tags = "流程表单控制器", value = "FlowForm")
@RestController
@RequestMapping("/Form")
public class FlowFormController implements FlowFormApi {
    @Autowired
    private FlowFormService flowFormService;

    @Autowired
    private UserProvider userProvider;

    @Autowired
    private UserApi userService;

    @Autowired
    private FileApi fileExport;

    @Autowired
    private ConfigValueUtil configValueUtil;

    @Autowired
    private FlowFormRelationService flowFormRelationService;

    @ApiOperation("表单列表")
    @GetMapping
    public ActionResult getList(FlowFormPage flowFormPage) {
        List<FlowFormEntity> list = flowFormService.getList(flowFormPage);
        List<FlowFormVo> listVo = JsonUtil.getJsonToList(list, FlowFormVo.class);
        List<FlowFormVo> flowEngineForm = new ArrayList<>();
        listVo.stream().forEach(item -> {
            if(item.getDeleteMark()==null || item.getDeleteMark()==0) {
                if (StringUtil.isNotEmpty(item.getCreatorUserId())) {
                    UserInfoVO info = userService.getInfo(item.getCreatorUserId()).getData();
                    if(info != null) {
                        item.setCreatorUser(info.getRealName() + "/" + info.getAccount());
                    }
                }
                if (StringUtil.isNotEmpty(item.getLastModifyUserId())) {
                    UserInfoVO info = userService.getInfo(item.getLastModifyUserId()).getData();
                    if(info != null) {
                        item.setLastModifyUser(info.getRealName() + "/" + info.getAccount());
                    }
                }
                flowEngineForm.add(item);
            }
        });
        PaginationVO paginationVO = JsonUtil.getJsonToBean(flowFormPage, PaginationVO.class);
        return ActionResult.page(flowEngineForm, paginationVO);
    }

    @ApiOperation("表单下拉列表")
    @GetMapping("/select")
    public ActionResult getListForSelect(FlowFormPage flowFormPage) {
        List<FlowFormEntity> list = flowFormService.getListForSelect(flowFormPage);
        List<FlowSelectVo> listVo = JsonUtil.getJsonToList(list, FlowSelectVo.class);
        PaginationVO paginationVO = JsonUtil.getJsonToBean(flowFormPage, PaginationVO.class);
        return ActionResult.page(listVo, paginationVO);
    }

    @ApiOperation("查看")
    @GetMapping("/{id}")
    public ActionResult getInfo(@PathVariable("id") String id) {
        FlowFormEntity entity = flowFormService.getById(id);
        FormDraftJsonModel formDraft = JsonUtil.getJsonToBean(entity.getDraftJson(), FormDraftJsonModel.class);
        FlowFormVo vo = JsonUtil.getJsonToBean(entity, FlowFormVo.class);
        if (formDraft != null) {
            vo.setDraftJson(Optional.ofNullable(formDraft.getDraftJson()).orElse(null));
            vo.setTableJson(formDraft.getTableJson());
        }
        return ActionResult.success(vo);
    }

    @ApiOperation("保存表单")
    @PostMapping
    public ActionResult save(@RequestBody FlowFormModel formModel) throws WorkFlowException {
        FlowFormEntity entity = JsonUtil.getJsonToBean(formModel, FlowFormEntity.class);
        //判断子表是否复用
        if (formModel.getFormType() == 2 && entity.getDraftJson() != null) {
            RecursionForm recursionForm = new RecursionForm();
            FormDataModel formData = JsonUtil.getJsonToBean(entity.getDraftJson(), FormDataModel.class);
            List<FieLdsModel> list = JsonUtil.getJsonToList(formData.getFields(), FieLdsModel.class);
            recursionForm.setList(list);
            List<TableModel> tableModelList = JsonUtil.getJsonToList(entity.getTableJson(), TableModel.class);
            recursionForm.setTableModelList(tableModelList);
            if (FormCloumnUtil.repetition(recursionForm, new ArrayList<>())) {
                return ActionResult.fail("子表重复");
            }
        }
        //判断名称是否重复
        if (flowFormService.isExistByFullName(entity.getFullName(), entity.getId())) {
            return ActionResult.fail(MsgCode.EXIST001.get());
        }
        //判断编码是否重复
        if (flowFormService.isExistByEnCOde(entity.getEnCode(), entity.getId())) {
            return ActionResult.fail(MsgCode.EXIST002.get());
        }
        entity.setCreatorUserId(userProvider.get().getUserId());
        entity.setCreatorTime(new Date());
        entity.setEnabledMark(0);//首次创建为未发布
        flowFormService.create(entity);
        return ActionResult.success(MsgCode.SU002.get());
    }

    @ApiOperation("修改表单")
    @PostMapping("/Update")
    public ActionResult update(@RequestBody FlowFormModel formModel) throws Exception {
        FlowFormEntity entity = JsonUtil.getJsonToBean(formModel, FlowFormEntity.class);
        if (flowFormService.isExistByFullName(entity.getFullName(), entity.getId())) {
            return ActionResult.fail(MsgCode.EXIST001.get());
        }
        if (flowFormService.isExistByEnCOde(entity.getEnCode(), entity.getId())) {
            return ActionResult.fail(MsgCode.EXIST002.get());
        }
        entity.setLastModifyUserId(userProvider.get().getUserId());
        entity.setLastModifyTime(new Date());
        //判断子表是否复用
        List<TableModel> tableModelList = JsonUtil.getJsonToList(entity.getTableJson(), TableModel.class);
        //在已发布的状态下 删表动作禁用
        if (formModel.getFormType() == 2 && entity.getEnabledMark() == 1 && tableModelList.size() == 0) {
            return ActionResult.fail(MsgCode.VS408.get());
        }
        if (formModel.getFormType() == 2 && tableModelList.size() > 0) {
            RecursionForm recursionForm = new RecursionForm();
            FormDataModel formData = JsonUtil.getJsonToBean(entity.getDraftJson(), FormDataModel.class);
            List<FieLdsModel> list = JsonUtil.getJsonToList(formData.getFields(), FieLdsModel.class);
            recursionForm.setList(list);
            recursionForm.setTableModelList(tableModelList);
            if (FormCloumnUtil.repetition(recursionForm, new ArrayList<>())) {
                return ActionResult.fail("子表重复");
            }

        }
        boolean b = flowFormService.update(entity);
        if (b) {
            return ActionResult.success(MsgCode.SU004.get());
        }
        return ActionResult.fail(MsgCode.FA002.get());
    }

    @ApiOperation("发布/回滚")
    @PostMapping("/Release/{id}")
    public ActionResult release(@PathVariable("id") String id, @RequestParam("isRelease") Integer isRelease) throws WorkFlowException {
        return flowFormService.release(id, isRelease);
    }

    @ApiOperation("复制表单")
    @GetMapping("/{id}/Actions/Copy")
    public ActionResult copyForm(@PathVariable("id") String id) {
        try {
            boolean b = flowFormService.copyForm(id);
            if (b) {
                return ActionResult.success(MsgCode.SU007.get());
            }
        } catch (Exception e) {
            return ActionResult.fail("已到达该模板复制上限，请复制源模板!");
        }

        return ActionResult.fail("复制失败");
    }

    @ApiOperation("删除表单")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) {
        //todo 该表单已被流程引用，无法删除 -完成
        List<FlowFormRelationEntity> listByFormId = flowFormRelationService.getListByFormId(id);
        if (CollectionUtils.isNotEmpty(listByFormId)) {
            return ActionResult.fail("该表单已被流程引用，无法删除！");
        }
        boolean b = flowFormService.removeById(id);
        if (b) {
            return ActionResult.success(MsgCode.SU003.get());
        }
        return ActionResult.fail(MsgCode.FA003.get());
    }


    @ApiOperation("工作流表单导出")
    @GetMapping("/{id}/Actions/ExportData")
    public ActionResult exportData(@PathVariable("id") String id) throws WorkFlowException {
        FlowFormEntity entity = flowFormService.getById(id);
        DownloadVO downloadVO = fileExport.exportFile(new ExportModel(entity,fileExport.getPath(FileTypeConstant.TEMPORARY),UserProvider.getToken(), entity.getFullName(), ModuleTypeEnum.FLOW_FLOWDFORM.getTableName()));
        return ActionResult.success(downloadVO);
    }


    @ApiOperation("工作流表单导入")
    @PostMapping(value = "/Actions/ImportData", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ActionResult ImportData(@RequestPart("file") MultipartFile multipartFile) throws WorkFlowException {
        //判断是否为.json结尾
        if (FileUtil.existsSuffix(multipartFile, ModuleTypeEnum.FLOW_FLOWDFORM.getTableName())) {
            return ActionResult.fail(MsgCode.IMP002.get());
        }
        //获取文件内容
        String fileContent = FileUtil.getFileContent(multipartFile);
        FlowFormEntity vo = JsonUtil.getJsonToBean(fileContent, FlowFormEntity.class);
        return flowFormService.ImportData(vo);
    }

    @ApiOperation("获取表单字段列表")
    @GetMapping(value = "/{id}/getField")
    public ActionResult getField(@PathVariable("id") String id) {
        FlowFormEntity entity = flowFormService.getById(id);
        if (entity == null || entity.getEnabledMark() != 1) return ActionResult.fail("表单不存在或者未发布！");
        FlowFormVo vo = JsonUtil.getJsonToBean(entity, FlowFormVo.class);
        List<FlowFieldModel> list = new ArrayList<>();
        if (vo.getFormType() == 0) {//0系统表单
            list = JsonUtil.getJsonToList(vo.getPropertyJson(), FlowFieldModel.class);
        } else {
            JSONObject objects = JSONObject.parseObject(vo.getPropertyJson());
            JSONArray arr = objects.getJSONArray("fields");
            for (Object obj : arr) {
                JSONObject object = (JSONObject) obj;
                FlowFieldModel flowFieldModel = new FlowFieldModel();
                JSONObject config = object.getJSONObject("__config__");
                flowFieldModel.setFiledId(object.get("__vModel__").toString())
                        .setFiledName(config.get("label").toString())
                        .setScipKey(config.get("scipKey").toString())
                        .setRequired(config.get("required").toString());
                list.add(flowFieldModel);
            }
        }
        return ActionResult.success(list);
    }

    @Override
    @ApiOperation("流程引用表单保存")
    @PostMapping("/saveFlowIdByFormIds/{flowId}")
    public ActionResult saveFlowIdByFormIds(@PathVariable("flowId") String flowId, @RequestBody List<String> formIds) {
        flowFormRelationService.saveFlowIdByFormIds(flowId, formIds);
        return ActionResult.success();
    }

    /**
     * 获取引擎id
     *
     * @return
     */
    @ApiOperation("获取引擎id")
    @GetMapping("/getFormById/{id}")
    public ActionResult getFormById(@PathVariable("id") String id) throws WorkFlowException {
        FlowTempInfoModel model = flowFormService.getFormById(id);
        return ActionResult.success("获取成功", model);
    }


    @Override
    @ApiOperation("根据流程id获取表单信息")
    @GetMapping("/getFlowIdList/{flowId}")
    public List<FlowFormEntity> getFlowIdList(@PathVariable("flowId") String flowId) {
        return flowFormService.getFlowIdList(flowId);
    }

    @Override
    @ApiOperation("更新功能表单关联流程id")
    @PostMapping("/updateForm")
    public void updateForm(@RequestBody FlowFormEntity entity) {
        flowFormService.updateForm(entity);
    }

    @Override
    @ApiOperation("获取表单详情")
    @GetMapping("/getById/{formId}")
    public FlowFormEntity getById(@PathVariable("formId")  String formId) {
        return flowFormService.getById(formId);
    }

    @Override
    @ApiOperation("修改或保存")
    @PostMapping("/saveOrUpdate")
    public void saveOrUpdate(@RequestBody FlowFormEntity flowFormEntity){
        flowFormService.saveOrUpdate(flowFormEntity);
    }

    @Override
    @ApiOperation("删除")
    @GetMapping("/remobeById")
    public void remobeById(@RequestParam("id") String id) {
        flowFormService.removeById(id);
    }
}

package scip.service.Impl;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.base.ActionResult;
import scip.constant.MsgCode;
import scip.entity.FlowFormEntity;
import scip.exception.WorkFlowException;
import scip.mapper.FlowFormMapper;
import scip.model.flow.FlowTempInfoModel;
import scip.model.form.FlowFormPage;
import scip.model.form.FormDraftJsonModel;
import scip.model.form.VisualTableModel;
import scip.model.visualJson.FieLdsModel;
import scip.model.visualJson.FormCloumnUtil;
import scip.model.visualJson.FormDataModel;
import scip.model.visualJson.TableModel;
import scip.model.visualJson.analysis.FormAllModel;
import scip.model.visualJson.analysis.RecursionForm;
import scip.service.FlowFormService;
import scip.util.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Service
public class FlowFormServiceImpl extends ServiceImpl<FlowFormMapper, FlowFormEntity> implements FlowFormService {

    @Autowired
    private UserProvider userProvider;

    @Autowired
    private FormTableCre formTableCre;

    @Autowired
    private ConcurrencyUtils concurrencyUtils;


    @Override
    public boolean isExistByFullName(String fullName, String id) {
        QueryWrapper<FlowFormEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowFormEntity::getFullName, fullName);
        if (!StringUtil.isEmpty(id)) {
            queryWrapper.lambda().ne(FlowFormEntity::getId, id);
        }
        return this.count(queryWrapper) > 0 ? true : false;
    }

    @Override
    public boolean isExistByEnCOde(String enCOde, String id) {
        QueryWrapper<FlowFormEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowFormEntity::getEnCode, enCOde);
        if (!StringUtil.isEmpty(id)) {
            queryWrapper.lambda().ne(FlowFormEntity::getId, id);
        }
        return this.count(queryWrapper) > 0 ? true : false;
    }

    @Override
    public Boolean create(FlowFormEntity entity) throws WorkFlowException {
        if (StringUtil.isEmpty(entity.getId())) {
            entity.setId(RandomUtil.uuId());
        }

        FormDataModel formDataModel = new FormDataModel();
        //判断是否要创表
        List<TableModel> tableModels = null;
        Map<String, Object> formMap = null;
        if (entity.getFormType() == 2 && entity.getDraftJson() != null) {
            formDataModel = JsonUtil.getJsonToBean(entity.getDraftJson(), FormDataModel.class);
            tableModels = JsonUtil.getJsonToList(entity.getTableJson(), TableModel.class);
            formMap = JsonUtil.stringToMap(entity.getDraftJson());
        }
        //是否开启安全锁
        Boolean concurrencyLock = formDataModel.getConcurrencyLock();
        int primaryKeyPolicy = formDataModel.getPrimaryKeyPolicy();

        //无表需要创表
        if (tableModels != null && tableModels.size() == 0) {//创建时不创表在发布之后创建表
//            List<FieLdsModel> list = JsonUtil.getJsonToList(formMap.get("fields"), FieLdsModel.class);
//            JSONArray formJsonArray = JsonUtil.getJsonToJsonArray(String.valueOf(formMap.get("fields")));
//
//            List<FormAllModel> formAllModel = new ArrayList<>();
//            RecursionForm recursionForm = new RecursionForm();
//            recursionForm.setTableModelList(JsonUtil.getJsonToList(entity.getTableJson(), TableModel.class));
//            recursionForm.setList(list);
//            FormCloumnUtil.recursionForm(recursionForm, formAllModel);
//
//            String tableName ="mt"+ RandomUtil.uuId();
//
//            String dbLinkId = entity.getDbLinkId();
//            VisualTableModel model = new VisualTableModel(formJsonArray, formAllModel, tableName, dbLinkId,entity.getFullName(),concurrencyLock,primaryKeyPolicy);
//            List<TableModel> tableModelList = formTableCre.tableList(model);
//
//            formMap.put("fields",formJsonArray);
//            //更新
//
//            entity.setDraftJson(JsonUtil.getObjectToString(formMap));
//            entity.setTableJson(JsonUtil.getObjectToString(tableModelList));
        } else if (entity.getTableJson() != null) {
            List<TableModel> visualTables = JsonUtil.getJsonToList(entity.getTableJson(), TableModel.class);
            TableModel mainTable = visualTables.stream().filter(f -> f.getTypeId().equals("1")).findFirst().orElse(null);
            //是否开启安全锁
            //在主表创建锁字段
            try {
                if (concurrencyLock) {
                    concurrencyUtils.createVersion(mainTable.getTable(), entity.getDbLinkId());
                }
                if (primaryKeyPolicy == 2) {
                    concurrencyUtils.createFlowTaskId(mainTable.getTable(), entity.getDbLinkId());
                }
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("创建锁字段失败");
                e.printStackTrace();
            }
        }
        entity.setDraftJson(JsonUtil.getObjectToString(new FormDraftJsonModel().setDraftJson(entity.getDraftJson()).setTableJson(entity.getTableJson())));
        return this.save(entity);
    }

    @Override
    public Boolean update(FlowFormEntity entity) throws Exception {
        List<TableModel> visualTables = JsonUtil.getJsonToList(entity.getTableJson(), TableModel.class);
        if (entity.getFormType() == 2 && visualTables.size() > 0) {
            FormDataModel formDataModel = JsonUtil.getJsonToBean(entity.getDraftJson(), FormDataModel.class);
            TableModel mainTable = visualTables.stream().filter(f -> f.getTypeId().equals("1")).findFirst().orElse(null);
            //是否开启安全锁
            Boolean concurrencyLock = formDataModel.getConcurrencyLock();
            if (concurrencyLock) {
                //在主表创建锁字段
                concurrencyUtils.createVersion(mainTable.getTable(), entity.getDbLinkId());
            }
            if (formDataModel.getPrimaryKeyPolicy() == 2) {
                concurrencyUtils.createFlowTaskId(mainTable.getTable(), entity.getDbLinkId());
            }
        }
        entity.setDraftJson(JsonUtil.getObjectToString(new FormDraftJsonModel().setDraftJson(entity.getDraftJson()).setTableJson(entity.getTableJson())));
        return this.updateById(entity);
    }


    @Override
    public List<FlowFormEntity> getList(FlowFormPage flowFormPage) {
        QueryWrapper<FlowFormEntity> queryWrapper = new QueryWrapper<>();
        if (StringUtil.isNotEmpty(flowFormPage.getKeyword())) {
            queryWrapper.lambda().like(FlowFormEntity::getFullName, flowFormPage.getKeyword());
        }
        if (flowFormPage.getFlowType() != null) {
            queryWrapper.lambda().eq(FlowFormEntity::getFlowType, flowFormPage.getFlowType());
        }
        if (flowFormPage.getFormType() != null) {
            queryWrapper.lambda().eq(FlowFormEntity::getFormType, flowFormPage.getFormType());
        }
        if (flowFormPage.getEnabledMark() != null) {
            queryWrapper.lambda().eq(FlowFormEntity::getEnabledMark, flowFormPage.getEnabledMark());
        }
        if (flowFormPage.getFlowType() == null || !flowFormPage.getFlowType().equals(1)) {
            queryWrapper.lambda().and(t -> t.ne(FlowFormEntity::getFlowType, 1).or().ne(FlowFormEntity::getFormType, 2));
        }
        queryWrapper.lambda().orderByAsc(FlowFormEntity::getSortCode);
        queryWrapper.lambda().orderByDesc(FlowFormEntity::getCreatorTime);
        Page<FlowFormEntity> page = new Page<>(flowFormPage.getCurrentPage(), flowFormPage.getPageSize());
        IPage<FlowFormEntity> list = this.page(page, queryWrapper);
        return flowFormPage.setData(list.getRecords(), list.getTotal());
    }

    @Override
    public List<FlowFormEntity> getListForSelect(FlowFormPage flowFormPage) {
        QueryWrapper<FlowFormEntity> queryWrapper = new QueryWrapper<>();
        if (StringUtil.isNotEmpty(flowFormPage.getKeyword())) {
            queryWrapper.lambda().like(FlowFormEntity::getFullName, flowFormPage.getKeyword());
        }
        if (flowFormPage.getFlowType() != null) {
            queryWrapper.lambda().eq(FlowFormEntity::getFlowType, flowFormPage.getFlowType());
        }
        if (flowFormPage.getFormType() != null) {
            queryWrapper.lambda().eq(FlowFormEntity::getFormType, flowFormPage.getFormType());
        }
        queryWrapper.lambda().eq(FlowFormEntity::getEnabledMark, 1);
        queryWrapper.lambda().orderByAsc(FlowFormEntity::getSortCode);
        queryWrapper.lambda().orderByDesc(FlowFormEntity::getCreatorTime);
        Page<FlowFormEntity> page = new Page<>(flowFormPage.getCurrentPage(), flowFormPage.getPageSize());
        IPage<FlowFormEntity> list = this.page(page, queryWrapper);
        return flowFormPage.setData(list.getRecords(), list.getTotal());
    }

    @Override
    public ActionResult release(String id, Integer isRelease) throws WorkFlowException {
        FlowFormEntity byId = this.getById(id);
        if (isRelease != null && isRelease == 0) {//回滚
            if (byId.getEnabledMark() != null && byId.getEnabledMark() == 1) {
                FlowFormEntity entity = new FlowFormEntity();
                entity.setId(id);
                entity.setDraftJson(JsonUtil.getObjectToString(new FormDraftJsonModel().setDraftJson(byId.getPropertyJson()).setTableJson(byId.getTableJson())));
//                entity.setDraftJson(byId.getPropertyJson());
                this.updateById(entity);
                return ActionResult.success("回滚成功");
            } else {
                return ActionResult.fail("该表单未发布，无法回滚表单内容");
            }
        }
        if (isRelease != null && isRelease == 1) {//发布
            FormDraftJsonModel formDraft = JsonUtil.getJsonToBean(byId.getDraftJson(), FormDraftJsonModel.class);
            if (StringUtil.isEmpty(formDraft.getDraftJson())) {
                return ActionResult.fail("该模板内表单内容为空，无法发布！");
            }
            FlowFormEntity entity = new FlowFormEntity();
            BeanUtils.copyProperties(byId, entity);
            entity.setId(id);
            entity.setEnabledMark(1);
            entity.setPropertyJson(formDraft.getDraftJson());
            entity.setTableJson(formDraft.getTableJson());
            entity.setLastModifyTime(new Date());
            entity.setLastModifyUserId(userProvider.get().getUserId());
            //判断是否要创表
            FormDataModel formDataModel = new FormDataModel();
            List<TableModel> tableModels = null;
            Map<String, Object> formMap = null;
            if (entity.getFormType() == 2 && formDraft.getDraftJson() != null) {
                formDataModel = JsonUtil.getJsonToBean(formDraft.getDraftJson(), FormDataModel.class);
                tableModels = JsonUtil.getJsonToList(formDraft.getTableJson(), TableModel.class);
                formMap = JsonUtil.stringToMap(formDraft.getDraftJson());
            }
            //是否开启安全锁
            Boolean concurrencyLock = formDataModel.getConcurrencyLock();
            int primaryKeyPolicy = formDataModel.getPrimaryKeyPolicy();
            //无表需要创表
            if (tableModels != null && tableModels.size() == 0) {
                List<FieLdsModel> list = JsonUtil.getJsonToList(formMap.get("fields"), FieLdsModel.class);
                JSONArray formJsonArray = JsonUtil.getJsonToJsonArray(String.valueOf(formMap.get("fields")));
                List<FormAllModel> formAllModel = new ArrayList<>();
                RecursionForm recursionForm = new RecursionForm();
                recursionForm.setTableModelList(JsonUtil.getJsonToList(entity.getTableJson(), TableModel.class));
                recursionForm.setList(list);
                FormCloumnUtil.recursionForm(recursionForm, formAllModel);
                String tableName = "mt" + RandomUtil.uuId();
                String dbLinkId = entity.getDbLinkId();
                VisualTableModel model = new VisualTableModel(formJsonArray, formAllModel, tableName, dbLinkId, entity.getFullName(), concurrencyLock, primaryKeyPolicy);
                List<TableModel> tableModelList = formTableCre.tableList(model);
                formMap.put("fields", formJsonArray);
                //更新
                entity.setDraftJson(JsonUtil.getObjectToString(formMap));
                entity.setPropertyJson(JsonUtil.getObjectToString(formMap));
                entity.setTableJson(JsonUtil.getObjectToString(tableModelList));
                entity.setDraftJson(JsonUtil.getObjectToString(new FormDraftJsonModel().setDraftJson(entity.getDraftJson()).setTableJson(entity.getTableJson())));
            }
            this.updateById(entity);
            return ActionResult.success(MsgCode.SU011.get());
        }
        return ActionResult.fail(MsgCode.FA011.get());
    }

    @Override
    public boolean copyForm(String id) {
        FlowFormEntity byId = this.getById(id);
        FlowFormEntity entity = new FlowFormEntity();
        BeanUtils.copyProperties(byId, entity);
        entity.setId(null);
        entity.setPropertyJson(null);
        if (byId.getEnabledMark() != null && byId.getEnabledMark() == 1) {
            entity.setDraftJson(JsonUtil.getObjectToString(new FormDraftJsonModel().setDraftJson(byId.getPropertyJson()).setTableJson(entity.getTableJson())));
        }
        String copyNum = UUID.randomUUID().toString().substring(0, 5);
        entity.setFullName(byId.getFullName() + ".副本" + copyNum);
        entity.setEnCode(byId.getEnCode() + copyNum);
        entity.setEnabledMark(0);
        entity.setCreatorUserId(userProvider.get().getUserId());
        entity.setCreatorTime(new Date());
        return this.save(entity);
    }


    @Override
    @DSTransactional
    public ActionResult ImportData(FlowFormEntity entity) throws WorkFlowException {
        if (entity != null) {
            if (isExistByFullName(entity.getFullName(), null)) {
                return ActionResult.fail("流程名称不能重复");
            }
            if (isExistByEnCOde(entity.getEnCode(), null)) {
                return ActionResult.fail("流程编码不能重复");
            }
            try {
                String userId = userProvider.get().getUserId();
                Date now = new Date();
                entity.setCreatorTime(now);
                entity.setCreatorUserId(userId);
                entity.setLastModifyUserId(userId);
                entity.setLastModifyTime(now);
                this.save(entity);
            } catch (Exception e) {
                throw new WorkFlowException(MsgCode.IMP003.get());
            }
            return ActionResult.success(MsgCode.IMP001.get());
        }
        return ActionResult.fail("导入数据格式不正确");
    }

    @Override
    public List<FlowFormEntity> getFlowIdList(String flowId) {
        QueryWrapper<FlowFormEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowFormEntity::getFlowId, flowId);
        return this.list(queryWrapper);
    }

    @Override
    public FlowTempInfoModel getFormById(String id) throws WorkFlowException {
        FlowTempInfoModel model = new FlowTempInfoModel();
        FlowFormEntity form = this.getById(id);
        if (form != null && StringUtil.isNotEmpty(form.getFlowId())) {
            model = this.baseMapper.findFLowInfo(form.getFlowId());
            if (model ==null) {
                throw new WorkFlowException("该功能配置的流程处于停用状态");
            }
        }
        return model;
    }

    @Override
    public void updateForm(FlowFormEntity entity) {
        UpdateWrapper<FlowFormEntity> wrapper = new UpdateWrapper<>();
        wrapper.lambda().eq(FlowFormEntity::getId, entity.getId());
        wrapper.lambda().set(FlowFormEntity::getFlowId, entity.getFlowId());
        this.update(wrapper);
    }


}

package scip.service.Impl;

import scip.base.DataSourceApi;
import scip.database.model.entity.DbLinkEntity;
import scip.entity.FlowFormEntity;
import scip.exception.DataException;
import scip.exception.WorkFlowException;
import scip.model.visualJson.FormDataModel;
import scip.model.visualJson.TableModel;
import scip.permission.entity.UserEntity;
import scip.service.FlowFormService;
import scip.service.FormDataService;
import scip.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class FlowDataServiceImpl implements FormDataService {
    @Autowired
    private FlowFormCustomUtils flowFormCustomUtils;
    @Autowired
    private FlowFormHttpReqUtils flowFormHttpReqUtils;

    @Autowired
    private FlowFormService flowFormService;
    @Autowired
    private DataSourceApi dblinkService;
    @Autowired
    private FlowFormDataUtil flowDataUtil;

    @Override
    public void create(String formId, String id, Map<String, Object> map) throws WorkFlowException {
        FlowFormEntity flowFormEntity = flowFormService.getById(formId);
        //判断是否为系统表单
        boolean b = flowFormEntity.getFormType() == 1;
        if (b) {
            flowFormHttpReqUtils.create(flowFormEntity, id, UserProvider.getToken(), map);
        } else {
            flowFormCustomUtils.create(flowFormEntity, id, map, null);
        }
    }

    @Override
    public void update(String formId, String id, Map<String, Object> map) throws WorkFlowException, SQLException, DataException {
        FlowFormEntity flowFormEntity = flowFormService.getById(formId);
        //判断是否为系统表单
        boolean b = flowFormEntity.getFormType() == 1;
        if (b) {
            flowFormHttpReqUtils.update(flowFormEntity, id, UserProvider.getToken(), map);
        } else {
            flowFormCustomUtils.update(flowFormEntity, id, map);
        }
    }

    @Override
    public void saveOrUpdate(String formId, String id, Map<String, Object> map, UserEntity delegateUser) throws WorkFlowException {
        FlowFormEntity flowFormEntity = flowFormService.getById(formId);
        Integer formType = flowFormEntity.getFormType();
        //系统表单
        if (formType == 1) {
            flowFormHttpReqUtils.saveOrUpdate(flowFormEntity, id, UserProvider.getToken(), map);
        } else {
            try {
                flowFormCustomUtils.saveOrUpdate(flowFormEntity, id, map, delegateUser);
            } catch (SQLException sqlException) {
                sqlException.printStackTrace();
            } catch (DataException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public boolean delete(String formId, String id) throws Exception {
        FlowFormEntity flowFormEntity = flowFormService.getById(formId);
        List<TableModel> tableModels = JsonUtil.getJsonToList(flowFormEntity.getTableJson(), TableModel.class);
        FormDataModel formData = JsonUtil.getJsonToBean(flowFormEntity.getPropertyJson(), FormDataModel.class);
        Integer primaryKeyPolicy = formData.getPrimaryKeyPolicy();
        DbLinkEntity linkEntity = StringUtil.isNotEmpty(flowFormEntity.getDbLinkId()) ? dblinkService.getInfo(flowFormEntity.getDbLinkId()) : null;
        flowDataUtil.deleteTable(id, primaryKeyPolicy, tableModels, linkEntity);
        return true;
    }

    @Override
    public Map<String, Object> info(String formId, String id) {
        FlowFormEntity flowFormEntity = flowFormService.getById(formId);
        Map<String, Object> allDataMap = new HashMap();
        //判断是否为系统表单
        boolean b = flowFormEntity.getFormType() == 1;
        if (b) {
            allDataMap = flowFormHttpReqUtils.info(flowFormEntity, id, UserProvider.getToken());
        } else {
            allDataMap = flowFormCustomUtils.info(flowFormEntity, id);
        }
        return allDataMap;
    }
}

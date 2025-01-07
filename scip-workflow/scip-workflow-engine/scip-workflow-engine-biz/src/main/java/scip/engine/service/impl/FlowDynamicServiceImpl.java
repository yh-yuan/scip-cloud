package scip.engine.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import scip.base.UserInfo;
import scip.engine.entity.FlowFormDataEntity;
import scip.engine.entity.FlowTemplateEntity;
import scip.engine.entity.FlowTemplateJsonEntity;
import scip.engine.enums.FlowStatusEnum;
import scip.engine.model.flowbefore.FlowTemplateAllModel;
import scip.engine.model.flowengine.FlowModel;
import scip.engine.model.flowengine.shuntjson.childnode.ChildNode;
import scip.engine.service.FlowDynamicService;
import scip.engine.service.FlowTaskNewService;
import scip.engine.service.ScipFlowFormDataService;
import scip.engine.util.FlowTaskUtil;
import scip.engine.util.ServiceAllUtil;
import scip.exception.WorkFlowException;
import scip.permission.entity.UserEntity;
import scip.util.JsonUtil;
import scip.util.RandomUtil;
import scip.util.StringUtil;

import java.util.List;
import java.util.Map;

/**
 * 在线开发工作流
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Slf4j
@Service
public class FlowDynamicServiceImpl implements FlowDynamicService {


    @Autowired
    public ServiceAllUtil serviceUtil;
    @Autowired
    private FlowTaskUtil flowTaskUtil;
    @Autowired
    private FlowTaskNewService flowTaskNewService;

    @Autowired
    private ScipFlowFormDataService flowFormDataService;

    @Override
    @DSTransactional
    public void flowTask(FlowModel flowModel, FlowStatusEnum flowStatus, String formId) throws WorkFlowException {
        //流程数据
        switch (flowStatus) {
            case save:
                flowTaskNewService.save(flowModel);
                break;
            case submit:
                //todo 获取表单最新数据
                //flowModel.setFormData(flowTaskUtil.infoData(formId, flowModel.getProcessId()));
                flowTaskNewService.submit(flowModel);
                break;
            default:
                break;
        }
    }

    @Override
    @DSTransactional
    public void createOrUpdate(FlowModel flowModel) throws WorkFlowException {
        FlowTemplateAllModel model = flowTaskUtil.templateJson(flowModel.getFlowId());
        FlowTemplateJsonEntity templateJson = model.getTemplateJson();
        FlowTemplateEntity template = model.getTemplate();
        ChildNode childNode = JsonUtil.getJsonToBean(templateJson.getFlowTemplateJson(), ChildNode.class);
        String formId = childNode.getProperties().getFormId();
        String processId = flowModel.getProcessId();
        Map<String, Object> formData = flowModel.getFormData();
        //todo 调用表单保存数据


        if(StringUtil.isNotEmpty(flowModel.getId())) {
            serviceUtil.createOrUpdateDelegateUser(formId, processId, formData, serviceUtil.getUserInfo(flowModel.getUserId()));
            FlowStatusEnum statusEnum = FlowStatusEnum.submit.getMessage().equals(flowModel.getStatus()) ? FlowStatusEnum.submit :
                    FlowStatusEnum.save.getMessage().equals(flowModel.getStatus()) ? FlowStatusEnum.save : FlowStatusEnum.none;
            this.flowTask(flowModel, statusEnum, formId);
        } else {
            serviceUtil.createOrUpdateDelegateUser(formId, processId, formData, serviceUtil.getUserInfo(flowModel.getUserId()));
            FlowStatusEnum statusEnum = FlowStatusEnum.submit.getMessage().equals(flowModel.getStatus()) ? FlowStatusEnum.submit :
                    FlowStatusEnum.save.getMessage().equals(flowModel.getStatus()) ? FlowStatusEnum.save : FlowStatusEnum.none;
            flowModel.setId(processId);
            this.flowTask(flowModel, statusEnum, formId);
        }

        /**
         * scip 表单保存
         */
        FlowFormDataEntity flowFormDataEntity = flowFormDataEntityFactory(flowModel.getId(), formId, formData);
        flowFormDataService.create(flowFormDataEntity);

    }

    @Override
    @DSTransactional
    public void batchCreateOrUpdate(FlowModel flowModel) throws WorkFlowException {
        UserInfo userInfo = flowModel.getUserInfo();
        List<String> batchUserId = flowModel.getDelegateUserList();
        boolean isBatchUser = batchUserId.size() == 0;
        if (isBatchUser) {
            batchUserId.add(userInfo.getUserId());
        }
        for (String id : batchUserId) {
            FlowModel model = JsonUtil.getJsonToBean(flowModel, FlowModel.class);
            model.setDelegateUser(isBatchUser ? model.getDelegateUser() : userInfo.getUserId());
            model.setProcessId(StringUtil.isNotEmpty(model.getId()) ? model.getId() : RandomUtil.uuId());
            if (!isBatchUser) {
                UserEntity userEntity = serviceUtil.getUserInfo(id);
                if (userEntity != null) {
                    UserInfo info = new UserInfo();
                    info.setUserName(userEntity.getRealName());
                    info.setUserId(userEntity.getId());
                    model.setUserInfo(info);
                }
            }
            model.setUserId(id);
            this.createOrUpdate(model);
        }
    }

    private FlowFormDataEntity flowFormDataEntityFactory(String id, String formId, Map<String, Object> formData) {
        FlowFormDataEntity flowFormDataEntity = new FlowFormDataEntity();
        flowFormDataEntity.setFId(id);
        flowFormDataEntity.setFormId(formId);
        JSONObject jsonObject = new JSONObject(formData);
        flowFormDataEntity.setFormData(jsonObject.toJSONString());
        return flowFormDataEntity;
    }

}

package scip.engine.future.sendMsg;

import lombok.Builder;
import lombok.experimental.FieldNameConstants;
import scip.base.UserInfo;
import scip.engine.entity.*;
import scip.engine.job.WorkJobUtil;
import scip.engine.job.WorkTimeoutJobUtil;
import scip.engine.model.flowbefore.FlowTemplateAllModel;
import scip.engine.model.flowengine.FlowModel;
import scip.engine.model.flowengine.shuntjson.childnode.LimitModel;
import scip.engine.model.flowengine.shuntjson.nodejson.ChildNodeList;
import scip.engine.model.flowmessage.FlowMsgModel;
import scip.engine.model.flowtask.FlowApproveModel;
import scip.engine.model.flowtask.WorkJobModel;
import scip.engine.model.flowtask.WorkTimeoutJobModel;
import scip.engine.service.FlowTaskCirculateService;
import scip.engine.service.FlowTaskNodeService;
import scip.engine.util.FlowMsgUtil;
import scip.engine.util.FlowNature;
import scip.engine.util.FlowTaskUtil;
import scip.util.JsonUtil;
import scip.util.RedisUtil;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Callable;


@Builder
public class SendMsgCallable implements Callable<Boolean> {

    private FlowTaskUtil flowTaskUtil;

    private FlowMsgUtil flowMsgUtil;

    private FlowTaskCirculateService flowTaskCirculateService;

    private FlowTaskNodeService flowTaskNodeService;

    private ChildNodeList start;

    private FlowModel flowModel;

    private FlowTaskNodeEntity startNode;

    private FlowTaskEntity flowTask;

    private FlowTaskOperatorRecordEntity operatorRecord;

    private List<FlowTaskNodeEntity> taskNodeList;

    private List<FlowTaskOperatorEntity> operatorList;

    private List<String> nodeList;

    private UserInfo userInfo;

    private WorkTimeoutJobUtil workTimeoutJobUtil;

    private RedisUtil redisUtil;

    private Boolean isRejectId;

    public SendMsgCallable(FlowTaskUtil flowTaskUtil, FlowMsgUtil flowMsgUtil,
                           FlowTaskCirculateService flowTaskCirculateService,
                           FlowTaskNodeService flowTaskNodeService, ChildNodeList start,
                           FlowModel flowModel, FlowTaskNodeEntity startNode,
                           FlowTaskEntity flowTask, FlowTaskOperatorRecordEntity operatorRecord,
                           List<FlowTaskNodeEntity> taskNodeList, List<FlowTaskOperatorEntity> operatorList,
                           List<String> nodeList, UserInfo userInfo, WorkTimeoutJobUtil workTimeoutJobUtil,
                           RedisUtil redisUtil, Boolean isRejectId) {
        this.flowTaskUtil = flowTaskUtil;
        this.flowMsgUtil = flowMsgUtil;
        this.flowTaskCirculateService = flowTaskCirculateService;
        this.flowTaskNodeService = flowTaskNodeService;
        this.start = start;
        this.flowModel = flowModel;
        this.startNode = startNode;
        this.flowTask = flowTask;
        this.operatorRecord = operatorRecord;
        this.taskNodeList = taskNodeList;
        this.operatorList = operatorList;
        this.nodeList = nodeList;
        this.userInfo = userInfo;
        this.workTimeoutJobUtil = workTimeoutJobUtil;
        this.redisUtil = redisUtil;
        this.isRejectId = isRejectId;
    }

    @Override
    public Boolean call() throws Exception {
        if(isRejectId) {
            //获取抄送人
            List<FlowTaskCirculateEntity> circulateList = new ArrayList<>();
            flowTaskUtil.circulateList(start, circulateList, flowModel);
            flowTaskCirculateService.create(circulateList);
            //开始事件
            flowMsgUtil.event(1, start, operatorRecord, flowModel);
            //保存节点数据
            startNode.setDraftData(flowTask.getFlowFormContentJson());
            flowTaskNodeService.update(startNode);
            //自动审批
            FlowApproveModel approveModel = FlowApproveModel.builder()
                    .operatorList(operatorList)
                    .taskNodeList(taskNodeList).flowTask(flowTask).flowModel(flowModel).isSubmit(true).build();
            flowTaskUtil.approve(approveModel);
            //发送消息
            FlowTemplateAllModel templateAllModel = flowTaskUtil.templateJson(flowModel.getFlowId());
            FlowMsgModel flowMsgModel = new FlowMsgModel();
            flowMsgModel.setCirculateList(circulateList);
            flowMsgModel.setNodeList(taskNodeList);
            flowMsgModel.setOperatorList(operatorList);
            flowMsgModel.setData(flowModel.getFormData());
            flowMsgModel.setFlowModel(flowModel);
            flowMsgModel.setTaskEntity(flowTask);
            flowMsgModel.setCopy(true);
            flowMsgModel.setFlowTemplateAllModel(templateAllModel);
            boolean isEnd = nodeList.contains(FlowNature.NodeEnd);
            if (isEnd && isRejectId) {
                flowMsgModel.setTaskNodeEntity(startNode);
            }
//        flowMsgUtil.message(flowMsgModel);
            //定时器
            WorkJobModel workJobModel = new WorkJobModel(flowModel.getProcessId(), flowMsgModel, userInfo);
            WorkJobUtil.insertRedis(workJobModel, redisUtil);
            //超时
            insTimeOutRedis(flowModel, operatorList, userInfo, flowTask, taskNodeList);
        }
        return true;
    }

    private void insTimeOutRedis(FlowModel flowModel, Collection<FlowTaskOperatorEntity> operatorList, UserInfo userInfo, FlowTaskEntity flowTask, List<FlowTaskNodeEntity> nodeList) {
        for (FlowTaskOperatorEntity operatorOne : operatorList) {
            FlowTaskNodeEntity taskNodeEntity = nodeList.stream().filter(t -> t.getId().equals(operatorOne.getTaskNodeId())).findFirst().orElse(null);
            boolean flag = ifInsRedis(taskNodeEntity, nodeList);
            if (flag) {
                WorkTimeoutJobModel workTimeoutJobModel = WorkTimeoutJobModel.builder().flowModel(flowModel)
                        .taskId(flowTask.getId()).taskNodeId(operatorOne.getTaskNodeId()).taskNodeOperatorId(operatorOne.getId()).operatorEntity(operatorOne)
                        .tenantId(userInfo.getTenantId()).tenantDbConnectionString(userInfo.getTenantDbConnectionString()).isAssignDataSource(userInfo.isAssignDataSource()).build();
                workTimeoutJobUtil.insertRedis(workTimeoutJobModel, redisUtil);
            }
        }
    }

    private boolean ifInsRedis(FlowTaskNodeEntity taskNodeEntity, List<FlowTaskNodeEntity> nodeList) {
        ChildNodeList childNode = JsonUtil.getJsonToBean(taskNodeEntity.getNodePropertyJson(), ChildNodeList.class);
        LimitModel timeLimitConfig = childNode.getProperties().getTimeLimitConfig();
        FlowTaskNodeEntity startNode = nodeList.stream().filter(t -> FlowNature.NodeStart.equals(t.getNodeType())).findFirst().orElse(null);
        if (timeLimitConfig.getOn() == 0) {
            return false;
        } else if (timeLimitConfig.getOn() == 2) {
            ChildNodeList childNodeStart = JsonUtil.getJsonToBean(startNode.getNodePropertyJson(), ChildNodeList.class);
            if (childNodeStart.getProperties().getTimeLimitConfig().getOn() == 0) {
                return false;
            }
        }
        return true;
    }
}

package scip.engine.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import scip.base.ActionResult;
import scip.base.UserInfo;
import scip.base.vo.PaginationVO;
import scip.constant.MsgCode;
import scip.engine.FlowTaskApi;
import scip.engine.entity.*;
import scip.engine.enums.FlowStatusEnum;
import scip.engine.model.FlowAuditWithUserInfo;
import scip.engine.model.flowbefore.FlowTemplateAllModel;
import scip.engine.model.flowengine.FlowAppPageModel;
import scip.engine.model.flowengine.FlowModel;
import scip.engine.model.flowengine.FlowPagination;
import scip.engine.model.flowtask.FlowRevokeModel;
import scip.engine.model.flowtask.FlowTaskListModel;
import scip.engine.model.flowtask.FlowTaskOperatorListModel;
import scip.engine.service.*;
import scip.engine.util.FlowNature;
import scip.engine.util.FlowTaskUtil;
import scip.exception.WorkFlowException;
import scip.util.JsonUtil;
import scip.util.RedisUtil;
import scip.util.UserProvider;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Api(tags = "api调用类", value = "flowTemplateJson")
@RestController
@RequestMapping("/Engine/flowTemplateJson")
public class FlowTempJsonComtroller implements FlowTaskApi {


    @Autowired
    private FlowTaskService flowTaskService;
    @Autowired
    private FlowTaskNewService flowTaskNewService;
    @Autowired
    private FlowTaskNodeService flowTaskNodeService;
    @Autowired
    private FlowDelegateService flowDelegateService;
    @Autowired
    private FlowTemplateService flowTemplateService;
    @Autowired
    private FlowTemplateJsonService flowTemplateJsonService;
    @Autowired
    private UserProvider userProvider;

    @Autowired
    private FlowTaskOperatorService flowTaskOperatorService;

    @Autowired
    private FlowTaskOperatorRecordService flowTaskOperatorRecordService;

    @Autowired
    private FlowDynamicService flowDynamicService;
    @Autowired
    private FlowTaskUtil flowTaskUtil;

    @Autowired
    private RedisUtil redisUtil;

    //———————————————流程任务数据——————————

    /**
     * 列表（获取已办待办列表-根据流程编码获取）
     * @return
     */
    @Override
    @PostMapping("/getWaitListByFlowTask")
    public List<FlowTaskListModel> getWaitListByFlowTask(@RequestBody FlowTaskEntity flowTaskEntity) {
        return flowTaskService.getWaitListByFlowTask(flowTaskEntity);
    }

    /**
     * 列表（待我审批）
     *
     * @return
     */
    @Override
    @GetMapping("/GetWaitList")
    public List<FlowTaskEntity> getWaitList() {
        return flowTaskService.getWaitList();
    }

    /**
     * 列表（我已审批）
     *
     * @return
     */
    @Override
    @GetMapping("/GetTrialList")
    public List<FlowTaskListModel> getTrialList() {
        return flowTaskService.getTrialList();
    }

    /**
     * 列表（待我审批）
     *
     * @return
     */
    @Override
    @GetMapping("/GetAllWaitList")
    public List<FlowTaskListModel> getAllWaitList() {
        return flowTaskService.getDashboardAllWaitList();
    }

    /**
     * 列表（订单状态）
     *
     * @return
     */
    @Override
    @GetMapping("/GetOrderStaList/{idAll}")
    public List<FlowTaskEntity> getOrderStaList(@PathVariable("idAll") String idAll) {
        List<String> id = Arrays.asList(idAll.split(","));
        return flowTaskService.getOrderStaList(id);
    }

    @Override
    @PostMapping("/GetTaskList")
    public List<FlowTaskEntity> getTaskList(String[] ids) {
        return flowTaskService.getInfosSubmit(ids, FlowTaskEntity::getStatus, FlowTaskEntity::getId, FlowTaskEntity::getProcessId);
    }

    /**
     * 撤回
     *
     * @param flowRevokeModel
     * @throws WorkFlowException
     */
    @Override
    @PostMapping("/Revoke")
    public void revoke(@RequestBody FlowRevokeModel flowRevokeModel) throws WorkFlowException {
        FlowModel flowModel = JsonUtil.getJsonToBean(flowRevokeModel.getFlowHandleModel(), FlowModel.class);
        flowTaskNewService.revoke(flowRevokeModel.getFlowTaskEntity(), flowModel);
    }

    /**
     * 流程节点
     *
     * @param id
     * @return
     */
    @Override
    @GetMapping("/getList/{id}")
    public List<FlowTaskNodeEntity> getList(@PathVariable("id") String id) {
        return flowTaskNodeService.getList(id);
    }

    /**
     * 流程节点信息
     *
     * @param id
     * @return
     */
    @Override
    @GetMapping("/getInfo")
    public FlowTaskNodeEntity getInfo(@RequestParam("id") String id) {
        return flowTaskNodeService.getInfo(id);
    }

    @Override
    @GetMapping("/getDelegateList")
    public List<FlowDelegateEntity> getDelegateList() {
        return flowDelegateService.getList();
    }

    //———————————————流程引擎数据——————————

    @Override
    @PostMapping(value = "/getListAll")
    public FlowAppPageModel getListAll(@RequestBody FlowPagination pagination) {
        List<FlowTemplateEntity> pageList = flowTemplateService.getListAll(pagination,true);
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        FlowAppPageModel model = new FlowAppPageModel(pageList, paginationVO);
        return model;
    }

    @Override
    @PostMapping("/getMainList")
    public List<FlowTemplateJsonEntity> getMainList(@RequestBody List<String> templaIdList) {
        List<FlowTemplateJsonEntity> list = flowTemplateJsonService.getMainList(templaIdList);
        return list;
    }

    @Override
    @PostMapping("/getTemplateJsonList")
    public List<FlowTemplateJsonEntity> getTemplateJsonList(@RequestBody List<String> templaJsonIdList) {
        List<FlowTemplateJsonEntity> list = flowTemplateJsonService.getTemplateJsonList(templaJsonIdList);
        return list;
    }

    @Override
    @GetMapping("/getFlowTemplateJsonEntity")
    public FlowTemplateJsonEntity getFlowTemplateJsonEntity(@RequestParam("id") String id) throws WorkFlowException {
        return flowTemplateJsonService.getInfo(id);
    }

    @Override
    @GetMapping("/getFlowTemplateEntity")
    public FlowTemplateEntity getFlowTemplateEntity(@RequestParam("id") String id) throws WorkFlowException {
        return flowTemplateService.getInfo(id);
    }

    @Override
    @GetMapping("/getInfoSubmit")
    public ActionResult<FlowTaskEntity> getInfoSubmit(@RequestParam("id") String id) {
        ActionResult result = new ActionResult();
        try {
            FlowTaskEntity info = flowTaskService.getInfo(id);
            result.setData(info);
        } catch (Exception e) {
        }
        return result;
    }

    @Override
    @PostMapping("/deleteFlowTask")
    public void deleteFlowTask(@RequestBody FlowTaskEntity taskEntity) throws WorkFlowException {
        flowTaskService.delete(taskEntity);
    }

    /**
     * 保存
     *
     * @param flowModel 动态表单
     * @return
     */
    @ApiOperation("保存")
    @PostMapping("/saveFlowModel")
    public ActionResult saveFlowModel(@RequestBody FlowModel flowModel) throws WorkFlowException {
        UserInfo userInfo = userProvider.get();
        flowModel.setUserInfo(userInfo);
        LambdaQueryWrapper<FlowTaskEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(FlowTaskEntity::getFlowCode,flowModel.getFlowCode());
        FlowTaskEntity flowTaskEntity = flowTaskService.getBaseMapper().selectOne(lambdaQueryWrapper);
        if (flowTaskEntity!=null){
            flowModel.setFlowId(flowTaskEntity.getFlowId());
            flowDynamicService.batchCreateOrUpdate(flowModel);
        }else {
            return ActionResult.fail("当前code未找到对应流程");
        }
        flowDynamicService.batchCreateOrUpdate(flowModel);
        String msg = FlowStatusEnum.save.getMessage().equals(flowModel.getStatus()) ? MsgCode.SU002.get() : MsgCode.SU006.get();
        return ActionResult.success(msg);
    }

    /**
     * 启动流程
     * @param flowModel 动态表单
     * @return
     */
    @ApiOperation("启动流程")
    @PostMapping("/startFlowModel")
    public ActionResult startFlowModel(@RequestBody FlowModel flowModel) throws WorkFlowException {
//        UserInfo userInfo = userProvider.get();
//        flowModel.setUserInfo(userInfo);
//        LambdaQueryWrapper<FlowTaskEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
//        lambdaQueryWrapper.eq(FlowTaskEntity::getFlowCode,flowModel.getFlowCode());
//        FlowTaskEntity flowTaskEntity = flowTaskService.getBaseMapper().selectOne(lambdaQueryWrapper);
//        if (flowTaskEntity!=null){
//            flowModel.setFlowId(flowTaskEntity.getFlowId());
//            flowDynamicService.batchCreateOrUpdate(flowModel);
//        }else {
//            return ActionResult.fail("当前code未找到对应流程");
//        }
//        flowDynamicService.batchCreateOrUpdate(flowModel);
//        String msg = FlowStatusEnum.save.getMessage().equals(flowModel.getStatus()) ? MsgCode.SU002.get() : MsgCode.SU006.get();
//        return ActionResult.success(msg);
        UserInfo userInfo = userProvider.get();
        flowModel.setUserInfo(userInfo);
        flowDynamicService.batchCreateOrUpdate(flowModel);
        String msg = FlowStatusEnum.save.getMessage().equals(flowModel.getStatus()) ? MsgCode.SU002.get() : MsgCode.SU006.get();
        return ActionResult.success(msg);
    }

    /**
     * 获取引擎id
     * @return
     */
    @ApiOperation("获取引擎id")
    @GetMapping("/getFlowIdByFlowCode/{flowCode}")
    public FlowTemplateJsonEntity getFlowIdByFlowCode(@PathVariable("flowCode") String flowCode) {
        FlowTemplateJsonEntity templateJson = new FlowTemplateJsonEntity();
        try {
            FlowTemplateEntity entity = flowTemplateService.getFlowIdByCode(flowCode);
            FlowTemplateAllModel template = flowTaskUtil.template(entity.getId());
            templateJson = template.getTemplateJson();
        } catch (WorkFlowException e) {
            e.printStackTrace();
        }
        return templateJson;
    }

    @Override
    @GetMapping("/getFlowTaskOperatorList/{id}")
    public FlowTaskOperatorListModel getFlowTaskOperatorList(@PathVariable("id") String id) {

        FlowTaskOperatorListModel flowTaskOperatorListModel = new FlowTaskOperatorListModel();
        flowTaskOperatorListModel.setFlowTaskId(id);
        flowTaskOperatorListModel.setFlowTaskOperatorEntities(flowTaskOperatorService.getListByFTaskId(id));
        flowTaskOperatorListModel.setFlowTaskOperatorRecordEntities(flowTaskOperatorRecordService.getListByFTaskId(id));
        return flowTaskOperatorListModel;
    }

    @Override
    @GetMapping("/getFlowTaskById/{id}")
    public FlowTaskEntity getFlowTaskById(@PathVariable("id") String id) throws WorkFlowException {
        return flowTaskService.getInfo(id);
    }

    @GetMapping("/getFlowTaskByTaskId/{id}")
    public ActionResult getFlowTaskByTaskId(@PathVariable("id") String id) throws WorkFlowException {
        return ActionResult.success(flowTaskService.getInfo(id));
    }

    @Override
    @GetMapping("/stopFlowTask/{id}")
    public void stopFlowTask(@PathVariable("id") String id) {
        flowTaskService.stopFlowTask(id);
    }


    @Override
    @PostMapping("/updateFlowTaskById")
    public void updateFlowTaskById(FlowTaskEntity entity) {
        flowTaskService.updateById(entity);
    }

    @Override
    @GetMapping("/getFlowTaskOperatorListByTaskId/{taskId}")
    public List<FlowTaskOperatorEntity> getFlowTaskOperatorListByTaskId (@PathVariable("taskId") String taskId) {
        return flowTaskService.getFlowTaskOperatorListByTaskId(taskId);
    }

    /**
     * 待我审核审核
     *
     * @param id        待办主键值
     * @param flowModel 流程经办
     * @return
     */
    @Override
    @ApiOperation("待我审核审核")
    @PostMapping("/Audit/{id}")
    public ActionResult audit(@PathVariable("id") String id, @RequestBody FlowAuditWithUserInfo flowModel) throws WorkFlowException {
        FlowTaskOperatorEntity operator = flowTaskOperatorService.getInfo(id);

        UserInfo userInfo = flowModel.getUserInfo();

        flowModel.setUserInfo(userInfo);
        FlowTaskEntity flowTask = flowTaskService.getInfo(operator.getTaskId());
        flowTaskNewService.permissions(operator.getHandleId(), flowTask, operator, "", flowModel);
        if (FlowNature.ProcessCompletion.equals(operator.getCompletion())) {
            String rejecttKey = userInfo.getTenantId() + id;
            if (redisUtil.exists(rejecttKey)) {
                throw new WorkFlowException(MsgCode.WF005.get());
            }
            redisUtil.insert(rejecttKey, id, 10);
            flowTaskNewService.auditAll(flowTask, operator, flowModel);
            return ActionResult.success("审核成功");
        } else {
            return ActionResult.fail(MsgCode.WF005.get());
        }
    }

    /**
     * 根据taskId查询tasknode列表
     */
    @Override
    @GetMapping("/getFlowTaskNodeListByTaskId/{taskId}")
    public List<FlowTaskNodeEntity> getFlowTaskNodeListByTaskId (@PathVariable("taskId") String taskId) {
        return flowTaskNodeService.getList(taskId);
    }

    @Override
    @GetMapping("/getFlowTaskNodeByNodeId/{nodeId}")
    public FlowTaskNodeEntity getFlowTaskNodeByNodeId (@PathVariable("nodeId") String nodeId) {
        return  flowTaskNodeService.getInfo(nodeId);
    }

    /**
     * 待我审核驳回
     *
     * @param id 待办主键值
     * @return
     */
    @Override
    @PostMapping("/Reject/{id}")
    public ActionResult reject(@PathVariable("id") String id, @RequestBody FlowAuditWithUserInfo flowModel) throws WorkFlowException {
        FlowTaskOperatorEntity operator = flowTaskOperatorService.getInfo(id);
        FlowTaskEntity flowTask = flowTaskService.getInfo(operator.getTaskId());
        UserInfo userInfo = flowModel.getUserInfo();
        flowModel.setUserInfo(userInfo);
        flowTaskNewService.permissions(operator.getHandleId(), flowTask, operator, "", flowModel);
        if (FlowNature.ProcessCompletion.equals(operator.getCompletion())) {
            String rejecttKey = userInfo.getTenantId() + id;
            if (redisUtil.exists(rejecttKey)) {
                throw new WorkFlowException(MsgCode.WF112.get());
            }
            redisUtil.insert(rejecttKey, id, 10);
            flowTaskNewService.rejectAll(flowTask, operator, flowModel);
            return ActionResult.success("退回成功");
        } else {
            return ActionResult.fail("已审核完成");
        }
    }

    @Override
    @PostMapping("/getFlowTaskNodeListWithoutUserId")
    public List<FlowTaskCurrentNode> getFlowTaskNodeListWithoutUserId(@RequestBody List<String> taskIds) {
        return flowTaskService.getFlowTaskNodeList(null, taskIds);
    }

    @Override
    @PostMapping("/getFlowTaskNodeList")
    public List<FlowTaskCurrentNode> getFlowTaskNodeList(@RequestBody List<String> taskIds) {
        UserInfo userInfo = UserProvider.getUser();
        return flowTaskService.getFlowTaskNodeList(userInfo.getUserId(), taskIds);
    }


    @Override
    @PostMapping("/getFlowTaskCurrentNodeList")
    public List<FlowTaskCurrentNode> getFlowTaskCurrentNodeList(@RequestBody List<String> taskIds) {
        UserInfo userInfo = UserProvider.getUser();
        return flowTaskService.getFlowTaskCurrentNodeList(userInfo.getUserId(), taskIds);
    }

    @Override
    @PostMapping("/getCurrentNodeName")
    public 	List<FlowTaskCurrentNode> getCurrentNodeName(@RequestBody List<String> taskIds) {
        return flowTaskService.getCurrentNodeName(taskIds);
    }
}

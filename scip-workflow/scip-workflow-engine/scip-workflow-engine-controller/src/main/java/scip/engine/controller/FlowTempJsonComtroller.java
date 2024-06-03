package scip.engine.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.UserInfo;
import scip.constant.MsgCode;
import scip.engine.FlowTaskApi;
import scip.engine.entity.*;
import scip.engine.enums.FlowStatusEnum;
import scip.engine.model.flowengine.FlowAppPageModel;
import scip.engine.model.flowengine.FlowModel;
import scip.engine.model.flowengine.FlowPagination;
import scip.engine.model.flowtask.FlowRevokeModel;
import scip.engine.model.flowtask.FlowTaskListModel;
import scip.engine.service.*;
import scip.base.ActionResult;
import scip.base.vo.PaginationVO;
import scip.exception.WorkFlowException;
import scip.util.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import scip.util.UserProvider;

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
    private FlowDynamicService flowDynamicService;

    //———————————————流程任务数据——————————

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
}

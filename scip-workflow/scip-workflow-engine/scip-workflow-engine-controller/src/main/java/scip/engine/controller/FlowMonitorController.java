package scip.engine.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.entity.SystemEntity;
import scip.engine.entity.FlowTaskEntity;
import scip.engine.model.flowmonitor.FlowMonitorListVO;
import scip.engine.model.flowtask.FlowAssistModel;
import scip.engine.model.flowtask.PaginationFlowTask;
import scip.engine.service.FlowTaskService;
import scip.engine.util.FlowTaskUtil;
import scip.engine.util.ServiceAllUtil;
import scip.base.ActionResult;
import scip.base.vo.PageListVO;
import scip.base.vo.PaginationVO;
import scip.constant.MsgCode;
import scip.exception.WorkFlowException;
import scip.permission.entity.UserEntity;
import scip.util.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 流程监控
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Api(tags = "流程监控", value = "FlowMonitor")
@RestController
@RequestMapping("/Engine/FlowMonitor")
public class FlowMonitorController {

    @Autowired
    private FlowTaskService flowTaskService;
    @Autowired
    private ServiceAllUtil serviceUtil;
    @Autowired
    private FlowTaskUtil flowTaskUtil;

    /**
     * 获取流程监控列表
     *
     * @param paginationFlowTask
     * @return
     */
    @ApiOperation("获取流程监控列表")
    @GetMapping
    public ActionResult<PageListVO<FlowMonitorListVO>> list(PaginationFlowTask paginationFlowTask) {
        SystemEntity systemEntity = flowTaskUtil.getSystemEntity();
        if (systemEntity != null && systemEntity.getIsMain() != null && systemEntity.getIsMain() == 0) {
            paginationFlowTask.setSystemId(systemEntity.getId());
        }

        List<FlowMonitorListVO> list = flowTaskService.getMonitorList(paginationFlowTask);
        List<UserEntity> userList = serviceUtil.getUserName(list.stream().map(t -> t.getCreatorUserId()).collect(Collectors.toList()));
        for (FlowMonitorListVO taskEntity : list) {
            //用户名称赋值
            UserEntity user = userList.stream().filter(t -> t.getId().equals(taskEntity.getCreatorUserId())).findFirst().orElse(null);
            taskEntity.setUserName(user != null ? user.getRealName() + "/" + user.getAccount() : "");
        }
        PaginationVO paginationVO = JsonUtil.getJsonToBean(paginationFlowTask, PaginationVO.class);
        return ActionResult.page(list, paginationVO);
    }

    /**
     * 批量删除流程监控
     *
     * @param assistModel 主键
     * @return
     */
    @ApiOperation("批量删除流程监控")
    @PostMapping("/Delete")
    public ActionResult delete(@RequestBody FlowAssistModel assistModel) throws WorkFlowException {
        String[] taskId = assistModel.getIds().split(",");
        flowTaskService.delete(taskId);
        return ActionResult.success(MsgCode.SU003.get());
    }

}

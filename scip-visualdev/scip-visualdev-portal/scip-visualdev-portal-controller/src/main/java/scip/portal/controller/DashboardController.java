package scip.portal.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import scip.EmailApi;
import scip.base.ActionResult;
import scip.base.vo.ListVO;
import scip.engine.FlowTaskApi;
import scip.engine.model.flowtask.FlowTaskListModel;
import scip.message.NoticeApi;
import scip.portal.model.*;
import scip.util.JsonUtil;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 主页控制器
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "主页控制器", description = "Home")
@RestController
@RequestMapping("/Dashboard")
public class DashboardController {
    @Autowired
    private FlowTaskApi flowTaskApi;

    @Autowired
    private NoticeApi noticeApi;

    @Autowired
    private EmailApi emailApi;

    /**
     * 获取我的待办
     *
     * @return
     */
    @ApiOperation("获取我的待办")
    @GetMapping("/FlowTodoCount")
    public ActionResult getFlowTodoCount() {
        FlowTodoCountVO vo = new FlowTodoCountVO();
        vo.setToBeReviewed(flowTaskApi.getWaitList() != null ? flowTaskApi.getWaitList().size() : 0);
        vo.setEntrust(flowTaskApi.getDelegateList() != null ? flowTaskApi.getDelegateList().size() : 0);
        List<FlowTaskListModel> flowDone = flowTaskApi.getTrialList();
        Map<String, List<FlowTaskListModel>> dataAll = flowDone.stream().collect(Collectors.groupingBy(FlowTaskListModel::getThisStepId));
        int flowDoneSize = 0;
        for (String key : dataAll.keySet()) {
            List<FlowTaskListModel> flowTaskListModels = dataAll.get(key).stream().sorted(Comparator.comparing(FlowTaskListModel::getCreatorTime).reversed()).collect(Collectors.toList());
            if (flowTaskListModels.size() > 0) {
                flowDoneSize++;
            }
        }
//        vo.setFlowDone(flowTaskApi.getTrialList() != null ? flowTaskApi.getTrialList().size() : 0);
        vo.setFlowDone(flowDoneSize);
        return ActionResult.success(vo);
    }

    /**
     * 获取通知公告
     *
     * @return
     */
    @ApiOperation("获取通知公告")
    @GetMapping("/Notice")
    public ActionResult getNotice() {
        List<NoticeVO> list = JsonUtil.getJsonToList(noticeApi.getNoticeList(), NoticeVO.class);
        ListVO<NoticeVO> voList = new ListVO();
        voList.setList(list);
        return ActionResult.success(voList);
    }

    /**
     * 获取未读邮件
     *
     * @return
     */
    @ApiOperation("获取未读邮件")
    @GetMapping("/Email")
    public ActionResult getEmail() {
        List<EmailVO> list = JsonUtil.getJsonToList(emailApi.getReceiveList(), EmailVO.class);
        ListVO<EmailVO> voList = new ListVO();
        voList.setList(list);
        return ActionResult.success(voList);
    }

    /**
     * 获取待办事项
     *
     * @return
     */
    @ApiOperation("获取待办事项")
    @GetMapping("/FlowTodo")
    public ActionResult getFlowTodo() {
        List<FlowTaskListModel> taskList = flowTaskApi.getAllWaitList();
        List<FlowTodoVO> list = new LinkedList<>();
        for (FlowTaskListModel taskEntity : taskList) {
            FlowTodoVO vo = JsonUtil.getJsonToBean(taskEntity, FlowTodoVO.class);
            vo.setTaskNodeId(taskEntity.getThisStepId());
            vo.setTaskOperatorId(taskEntity.getId());
            vo.setType(2);
            list.add(vo);
        }
        ListVO voList = new ListVO<>();
        voList.setList(list);
        return ActionResult.success(voList);
    }

    /**
     * 获取待办事项
     *
     * @return
     */
    @ApiOperation("获取已办事项")
    @GetMapping("/FlowDone")
    public ActionResult getFlowDone() {
        List<FlowTaskListModel> taskList = flowTaskApi.getTrialList();
        List<FlowTodoVO> list = new LinkedList<>();
        for (FlowTaskListModel taskEntity : taskList) {
            FlowTodoVO vo = JsonUtil.getJsonToBean(taskEntity, FlowTodoVO.class);
            vo.setTaskNodeId(taskEntity.getThisStepId());
            vo.setTaskOperatorId(taskEntity.getId());
            vo.setType(2);
            list.add(vo);
        }
        ListVO voList = new ListVO<>();
        voList.setList(list);
        return ActionResult.success(voList);
    }


    /**
     * 获取我的待办事项
     *
     * @return
     */
    @ApiOperation("获取我的待办事项")
    @GetMapping("/MyFlowTodo")
    public ActionResult getMyFlowTodo() {
        List<MyFlowTodoVO> list = JsonUtil.getJsonToList(flowTaskApi.getWaitList(), MyFlowTodoVO.class);
        ListVO<MyFlowTodoVO> voList = new ListVO();
        voList.setList(list);
        return ActionResult.success(voList);
    }
}

package scip.engine.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.entity.SystemEntity;
import scip.engine.entity.FlowTaskEntity;
import scip.engine.model.flowengine.FlowModel;
import scip.engine.model.flowlaunch.FlowLaunchListVO;
import scip.engine.model.flowtask.PaginationFlowTask;
import scip.engine.service.FlowTaskNewService;
import scip.engine.service.FlowTaskService;
import scip.engine.util.FlowNature;
import scip.base.ActionResult;
import scip.base.UserInfo;
import scip.base.vo.PaginationVO;
import scip.constant.MsgCode;
import scip.engine.util.FlowTaskUtil;
import scip.exception.WorkFlowException;
import scip.util.JsonUtil;
import scip.util.StringUtil;
import scip.util.UserProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 流程发起
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Api(tags = "流程发起", value = "FlowLaunch")
@RestController
@RequestMapping("/Engine/FlowLaunch")
public class FlowLaunchController {

    @Autowired
    private FlowTaskService flowTaskService;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private FlowTaskNewService flowTaskNewService;
    @Autowired
    private FlowTaskUtil flowTaskUtil;

    /**
     * 获取流程发起列表
     *
     * @param paginationFlowTask
     * @return
     */
    @ApiOperation("获取流程发起列表(带分页)")
    @GetMapping
    public ActionResult list(PaginationFlowTask paginationFlowTask) {
        SystemEntity systemEntity = flowTaskUtil.getSystemEntity();
        if (systemEntity != null && systemEntity.getIsMain() == 0) {
            paginationFlowTask.setSystemId(systemEntity.getId());
        }

        List<FlowTaskEntity> data = flowTaskService.getLaunchList(paginationFlowTask);
        List<FlowLaunchListVO> listVO = JsonUtil.getJsonToList(data, FlowLaunchListVO.class);
        flowTaskUtil.setSystemNameAndLastOperatorUser2(listVO);
        PaginationVO paginationVO = JsonUtil.getJsonToBean(paginationFlowTask, PaginationVO.class);
        return ActionResult.page(listVO, paginationVO);
    }

    /**
     * 删除流程发起
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("删除流程发起")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) throws WorkFlowException {
        FlowTaskEntity entity = flowTaskService.getInfo(id);
        if (entity != null) {
            if (entity.getFlowType() == 1) {
                return ActionResult.fail("功能流程不能删除");
            }
            if (!FlowNature.ParentId.equals(entity.getParentId()) && StringUtil.isNotEmpty(entity.getParentId())) {
                return ActionResult.fail(entity.getFullName()+"不能删除");
            }
            flowTaskService.delete(entity);
            return ActionResult.success(MsgCode.SU003.get());
        }
        return ActionResult.fail(MsgCode.FA003.get());
    }

    /**
     * 待我审核催办
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("发起催办")
    @PostMapping("/Press/{id}")
    public ActionResult press(@PathVariable("id") String id) throws WorkFlowException {
        FlowModel flowModel = new FlowModel();
        UserInfo userInfo = userProvider.get();
        flowModel.setUserInfo(userInfo);
        boolean flag = flowTaskNewService.press(id, flowModel);
        if (flag) {
            return ActionResult.success("催办成功");
        }
        return ActionResult.fail("未找到催办人");
    }

    /**
     * 撤回流程发起
     * 注意：在撤销流程时要保证你的下一节点没有处理这条记录；如已处理则无法撤销流程。
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("撤回流程发起")
    @PostMapping("/{id}/Actions/Withdraw")
    public ActionResult revoke(@PathVariable("id") String id, @RequestBody FlowModel flowModel) throws WorkFlowException {
        FlowTaskEntity flowTaskEntity = flowTaskService.getInfo(id);
        if(StringUtil.isNotEmpty(flowTaskEntity.getParentId())&&!"0".equals(flowTaskEntity.getParentId())){
            return ActionResult.fail("子流程不能撤回！");
        }
        UserInfo userInfo = userProvider.get();
        flowModel.setUserInfo(userInfo);
        flowTaskNewService.revoke(flowTaskEntity, flowModel);
        return ActionResult.success("撤回成功");
    }
}

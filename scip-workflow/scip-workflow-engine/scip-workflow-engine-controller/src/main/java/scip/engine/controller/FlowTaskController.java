package scip.engine.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.engine.enums.FlowStatusEnum;
import scip.engine.model.flowengine.FlowModel;
import scip.engine.service.FlowDynamicService;
import scip.base.ActionResult;
import scip.base.UserInfo;
import scip.constant.MsgCode;
import scip.exception.WorkFlowException;
import scip.util.UserProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 流程引擎
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Api(tags = "流程引擎", value = "FlowTask")
@RestController
@RequestMapping("/Engine/FlowTask" )
public class FlowTaskController{

    @Autowired
    private UserProvider userProvider;
    @Autowired
    private FlowDynamicService flowDynamicService;

    /**
     * 保存
     *
     * @param flowModel 动态表单
     * @return
     */
    @ApiOperation("保存")
    @PostMapping
    public ActionResult save(@RequestBody FlowModel flowModel) throws WorkFlowException {
        UserInfo userInfo = userProvider.get();
        flowModel.setUserInfo(userInfo);
        flowDynamicService.batchCreateOrUpdate(flowModel);
        String msg = FlowStatusEnum.save.getMessage().equals(flowModel.getStatus()) ? MsgCode.SU002.get() : MsgCode.SU006.get();
        return ActionResult.success(msg);
    }

    /**
     * 提交
     *
     * @param flowModel 动态表单
     * @return
     */
    @ApiOperation("提交")
    @PostMapping("/Update/{id}")
    public ActionResult submit(@RequestBody FlowModel flowModel, @PathVariable("id") String id) throws WorkFlowException {
        UserInfo userInfo = userProvider.get();
        flowModel.setUserInfo(userInfo);
        flowDynamicService.batchCreateOrUpdate(flowModel);
        String msg = FlowStatusEnum.save.getMessage().equals(flowModel.getStatus()) ? MsgCode.SU002.get() : MsgCode.SU006.get();
        return ActionResult.success(msg);
    }

}

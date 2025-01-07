package scip.engine.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.engine.entity.FlowDelegateEntity;
import scip.engine.model.flowcandidate.FlowCandidateUserModel;
import scip.engine.model.flowdelegate.*;
import scip.engine.model.flowtemplate.FlowPageListVO;
import scip.engine.service.FlowDelegateService;
import scip.base.ActionResult;
import scip.base.vo.ListVO;
import scip.base.vo.PageListVO;
import scip.base.vo.PaginationVO;
import scip.constant.MsgCode;
import scip.exception.DataException;
import scip.exception.WorkFlowException;
import scip.util.JsonUtil;
import scip.util.JsonUtilEx;
import scip.util.StringUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * 流程委托
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Api(tags = "流程委托", value = "FlowDelegate")
@RestController
@RequestMapping("/Engine/FlowDelegate")
public class FlowDelegateController {

    @Autowired
    private FlowDelegateService flowDelegateService;

    /**
     * 获取流程委托列表
     *
     * @param pagination
     * @return
     */
    @ApiOperation("获取流程委托列表")
    @GetMapping
    public ActionResult<PageListVO<FlowDelegatListVO>> list(FlowDelegatePagination pagination) {
        List<FlowDelegateEntity> list = flowDelegateService.getList(pagination);
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        List<FlowDelegatListVO> listVO = JsonUtil.getJsonToList(list, FlowDelegatListVO.class);
        return ActionResult.page(listVO, paginationVO);
    }

    /**
     * 获取流程委托信息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取流程委托信息")
    @GetMapping("/{id}")
    public ActionResult<FlowDelegateInfoVO> info(@PathVariable("id") String id) throws DataException {
        FlowDelegateEntity entity = flowDelegateService.getInfo(id);
        FlowDelegateInfoVO vo = JsonUtilEx.getJsonToBeanEx(entity, FlowDelegateInfoVO.class);
        return ActionResult.success(vo);
    }

    /**
     * 新建流程委托
     *
     * @param flowDelegateCrForm 实体对象
     * @return
     */
    @ApiOperation("新建流程委托")
    @PostMapping
    public ActionResult create(@RequestBody @Valid FlowDelegateCrForm flowDelegateCrForm) {
        FlowDelegateEntity entity = JsonUtil.getJsonToBean(flowDelegateCrForm, FlowDelegateEntity.class);
        if (entity.getUserId().equals(entity.getToUserId())) {
            return ActionResult.fail("委托人和被委托人相同，委托失败！");
        }
        if (alreadyDelegate(flowDelegateCrForm,null)) {
            return ActionResult.fail("操作失败，同一时间内有相同流程的委托！");
        }
        FlowDelegateCrForm flowReverse=new FlowDelegateCrForm();
        BeanUtils.copyProperties(flowDelegateCrForm,flowReverse);
        flowReverse.setUserId(flowDelegateCrForm.getToUserId());
        flowReverse.setToUserId(flowDelegateCrForm.getUserId());
        if (alreadyDelegate(flowReverse,null)) {
            return ActionResult.fail("操作失败，同一时间内有相同流程，不能相互委托！");
        }
        flowDelegateService.create(entity);
        return ActionResult.success(MsgCode.SU001.get());
    }
    /**
     * 判断是否已有委托
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    private boolean alreadyDelegate(FlowDelegateCrForm flowDelegateCrForm, String id) {
        List<FlowDelegateEntity> flowDelegateEntities = flowDelegateService.selectSameParamAboutDelaget(flowDelegateCrForm);
        for (FlowDelegateEntity delegate : flowDelegateEntities) {
            if(delegate.getId().equals(id)){continue;}
            //时间交叉
            if ((flowDelegateCrForm.getStartTime() <= delegate.getStartTime().getTime() && flowDelegateCrForm.getEndTime() >= delegate.getStartTime().getTime())||
                    (flowDelegateCrForm.getStartTime()>=delegate.getStartTime().getTime() && flowDelegateCrForm.getStartTime()<delegate.getEndTime().getTime())) {
                   if(StringUtil.isEmpty(flowDelegateCrForm.getFlowId())){
                       return  true;
                   }else{
                       if(StringUtil.isEmpty(delegate.getFlowId())){
                           return  true;
                       }else{
                           List<String> split =  Arrays.asList(delegate.getFlowId().split(","));
                           List<String> split1 = Arrays.asList(flowDelegateCrForm.getFlowId().split(","));
                           for(String srt:split){
                               if(split1.contains(srt)){
                                   return  true;
                               }
                           }
                       }
                   }
            }
        }
        return false;
    }

    /**
     * 更新流程委托
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("更新流程委托")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid FlowDelegateUpForm flowDelegateUpForm) {
        FlowDelegateEntity entity = JsonUtil.getJsonToBean(flowDelegateUpForm, FlowDelegateEntity.class);
        if (entity.getUserId().equals(entity.getToUserId())) {
            return ActionResult.fail("委托人和被委托人相同，委托失败");
        }

        if (alreadyDelegate(flowDelegateUpForm,id)) {
            return ActionResult.fail("操作失败，同一时间内有相同流程的委托！");
        }
        FlowDelegateCrForm flowReverse=new FlowDelegateCrForm();
        BeanUtils.copyProperties(flowDelegateUpForm,flowReverse);
        flowReverse.setUserId(flowDelegateUpForm.getToUserId());
        flowReverse.setToUserId(flowDelegateUpForm.getUserId());
        if (alreadyDelegate(flowReverse,id)) {
            return ActionResult.fail("操作失败，同一时间内有相同流程，不能相互委托！");
        }
        boolean flag = flowDelegateService.update(id, entity);
        if (flag == false) {
            return ActionResult.success(MsgCode.FA002.get());
        }
        return ActionResult.success(MsgCode.SU004.get());
    }

    /**
     * 删除流程委托
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("删除流程委托")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) {
        FlowDelegateEntity entity = flowDelegateService.getInfo(id);
        if (entity != null) {
            flowDelegateService.delete(entity);
            return ActionResult.success(MsgCode.SU003.get());
        }
        return ActionResult.fail(MsgCode.FA003.get());
    }


    /**
     * 被委托审核
     * 根据流程id和委托人id=查询被委托人
     *
     * @param userId 委托人
     * @return
     */
    @ApiOperation("被委托审核")
    @GetMapping("/getuser")
    public ActionResult getuser(@RequestParam("flowId") String flowId,
                                @RequestParam(value = "userId", required = false) String userId,
                                @RequestParam(value = "touserId", required = false) String touserId) {
        flowDelegateService.getUser(userId, flowId, touserId);
        return ActionResult.success();
    }

    /**
     * 被委托发起
     * 根据被委托人查询可发起的流程列表
     *
     * @return
     */
    @ApiOperation("被委托发起")
    @GetMapping("/getflow")
    public ActionResult getflow(FlowDelegateStartPagination pagination) {
        List<FlowPageListVO> getflow = flowDelegateService.getflow(pagination);
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        List<FlowPageListVO> listVO = JsonUtil.getJsonToList(getflow, FlowPageListVO.class);
        return ActionResult.page(listVO, paginationVO);
    }


    /**
     * 获取委托人
     * 根据被委托人查询可发起的流程列表
     *
     * @return
     * @Param flowId 流程版本id
     */
    @ApiOperation("获取委托人")
    @GetMapping("/userList")
    public ActionResult getUserListByFlowId(@RequestParam(value = "flowId") String flowId) throws WorkFlowException {
        ListVO<FlowCandidateUserModel> userListByFlowId = flowDelegateService.getUserListByFlowId(flowId);
        return ActionResult.success(userListByFlowId);
    }
}

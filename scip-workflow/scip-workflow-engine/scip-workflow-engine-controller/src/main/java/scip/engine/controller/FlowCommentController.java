package scip.engine.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.engine.entity.FlowCommentEntity;
import scip.engine.model.flowcomment.FlowCommentForm;
import scip.engine.model.flowcomment.FlowCommentInfoVO;
import scip.engine.model.flowcomment.FlowCommentListVO;
import scip.engine.model.flowcomment.FlowCommentPagination;
import scip.engine.service.FlowCommentService;
import scip.engine.util.ServiceAllUtil;
import scip.base.ActionResult;
import scip.base.UserInfo;
import scip.base.vo.PaginationVO;
import scip.constant.MsgCode;
import scip.exception.DataException;
import scip.permission.entity.UserEntity;
import scip.util.JsonUtil;
import scip.util.UploaderUtil;
import scip.util.UserProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 流程评论
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Api(tags = "流程评论", value = "Comment")
@RestController
@RequestMapping("/Engine/FlowComment")
public class FlowCommentController {


    @Autowired
    private ServiceAllUtil serviceUtil;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private FlowCommentService flowCommentService;

    /**
     * 获取流程评论列表
     *
     * @param pagination
     * @return
     */
    @ApiOperation("获取流程评论列表")
    @GetMapping
    public ActionResult list(FlowCommentPagination pagination) {
        List<FlowCommentEntity> list = flowCommentService.getlist(pagination);
        List<FlowCommentListVO> listVO = JsonUtil.getJsonToList(list, FlowCommentListVO.class);
        List<String> userId = list.stream().map(t -> t.getCreatorUserId()).collect(Collectors.toList());
        UserInfo userInfo = userProvider.get();
        List<UserEntity> userName = serviceUtil.getUserName(userId);
        for (FlowCommentListVO commentModel : listVO) {
            UserEntity userEntity = userName.stream().filter(t -> t.getId().equals(commentModel.getCreatorUserId())).findFirst().orElse(null);
            commentModel.setIsDel(commentModel.getCreatorUserId().equals(userInfo.getUserId()));
            commentModel.setCreatorUser(userEntity != null ? userEntity.getRealName() + "/" + userEntity.getAccount() : "");
            commentModel.setCreatorUserHeadIcon(userEntity != null ? UploaderUtil.uploaderImg(userEntity.getHeadIcon()) : commentModel.getCreatorUserHeadIcon());
        }
        PaginationVO vo = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        return ActionResult.page(listVO, vo);
    }

    /**
     * 获取流程评论信息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取流程评论信息")
    @GetMapping("/{id}")
    public ActionResult info(@PathVariable("id") String id) {
        FlowCommentEntity entity = flowCommentService.getInfo(id);
        FlowCommentInfoVO vo = JsonUtil.getJsonToBean(entity, FlowCommentInfoVO.class);
        return ActionResult.success(vo);
    }

    /**
     * 新建流程评论
     *
     * @param commentForm 实体对象
     * @return
     */
    @ApiOperation("新建流程评论")
    @PostMapping
    public ActionResult create(@RequestBody @Valid FlowCommentForm commentForm) throws DataException {
        FlowCommentEntity entity = JsonUtil.getJsonToBean(commentForm, FlowCommentEntity.class);
        flowCommentService.create(entity);
        return ActionResult.success(MsgCode.SU002.get());
    }

    /**
     * 更新流程评论
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("更新流程评论")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid FlowCommentForm commentForm) throws DataException {
        FlowCommentEntity info = flowCommentService.getInfo(id);
        if (info != null) {
            FlowCommentEntity entity = JsonUtil.getJsonToBean(commentForm, FlowCommentEntity.class);
            flowCommentService.update(id, entity);
            return ActionResult.success(MsgCode.SU004.get());
        }
        return ActionResult.fail(MsgCode.FA002.get());
    }

    /**
     * 删除流程评论
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("删除流程评论")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) {
        FlowCommentEntity entity = flowCommentService.getInfo(id);
        if (entity.getCreatorUserId().equals(userProvider.get().getUserId())) {
            flowCommentService.delete(entity);
            return ActionResult.success(MsgCode.SU003.get());
        }
        return ActionResult.success(MsgCode.FA003.get());
    }

}

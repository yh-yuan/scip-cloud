package scip.message.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.UserInfo;
import scip.base.vo.PaginationVO;
import scip.exception.DataException;
import scip.message.entity.IMContentEntity;
import scip.message.model.imrecord.PaginationImRecordModel;
import scip.message.model.websocket.MessageListVo;
import scip.message.service.IMContentService;
import scip.util.JsonUtil;
import scip.util.UserProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 聊天记录接口
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(value = "/ImRecord", tags = "聊天记录")
@RestController
@RequestMapping("/ImRecord")
public class ImRecordController {

    @Autowired
    private UserProvider userProvider;
    @Autowired
    private IMContentService imContentService;

    /**
     * 聊天记录
     * @param imRecordModel
     * @return
     */
    @ApiOperation("聊天记录列表")
    @GetMapping("/MessageList")
    public ActionResult messageList(PaginationImRecordModel imRecordModel) throws DataException {
        PaginationVO paginationVO = JsonUtil.getJsonToBean(imRecordModel, PaginationVO.class);
        List<IMContentEntity> data = imContentService.getMessageList(imRecordModel);
//                .stream().sorted(Comparator.comparing()).collect(Collectors.toList());
        List<MessageListVo> listVOS = JsonUtil.getJsonToList(data, MessageListVo.class);
        return ActionResult.page(listVOS, paginationVO);
    }

    /**
     * 更新已读
     * @param formUserId
     * @return
     */
    @ApiOperation("聊天记录列表")
    @PostMapping("/UpdateReadMessage")
    public void updateReadMessage(String formUserId) throws DataException {
        imContentService.readMessage(formUserId, UserProvider.getLoginUserId());
    }

}

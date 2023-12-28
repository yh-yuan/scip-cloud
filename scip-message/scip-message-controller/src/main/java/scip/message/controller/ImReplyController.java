package scip.message.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.vo.ListVO;
import scip.message.model.ImReplyListModel;
import scip.message.model.ImReplyListVo;
import scip.message.service.IMContentService;
import scip.message.service.ImReplyService;
import scip.permission.UserApi;
import scip.permission.entity.UserEntity;
import scip.util.JsonUtil;
import scip.util.UploaderUtil;
import scip.util.UserProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 消息会话接口
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "消息会话接口", value = "imreply")
@RestController
@RequestMapping("/imreply")
public class ImReplyController {
    @Autowired
    private ImReplyService imReplyService;
    @Autowired
    private IMContentService imContentService;
    @Autowired
    private UserApi userApi;
    @Autowired
    private UserProvider userProvider;

    /**
     * 获取消息会话列表
     *
     * @return
     */
    @ApiOperation("获取消息会话列表")
    @GetMapping
    public ActionResult getList() {
        List<ImReplyListModel> imReplyList = imReplyService.getImReplyList();
        //过滤 发送者删除标记
        imReplyList = imReplyList.stream().filter(t ->{
            if(t.getImreplySendDeleteMark() != null){
                return !t.getImreplySendDeleteMark().equals(userProvider.get().getUserId());
            }
            return true;
        }).collect(Collectors.toList());
        List<ImReplyListModel> imReplyLists = new ArrayList<>(imReplyList);
        for (ImReplyListModel vo : imReplyList) {
            UserEntity entity = userApi.getInfoById(vo.getId());
            if (entity == null || entity.getEnabledMark() == 0) {
                imReplyLists.remove(vo);
                continue;
            }
            //头像路径拼接
            vo.setHeadIcon(UploaderUtil.uploaderImg(vo.getHeadIcon()));
            //获取未读消息
            vo.setUnreadMessage(imContentService.getUnreadCount(vo.getId(), userProvider.get().getUserId()));
            //拼接账号和名称
            vo.setRealName(entity.getRealName());
            vo.setAccount(entity.getAccount());
            if(vo.getSendDeleteMark()!=null && vo.getSendDeleteMark().equals(userProvider.get().getUserId()) || vo.getDeleteMark()==1){
                vo.setLatestMessage("");
                vo.setMessageType("");
            }
        }
        //排序
        imReplyLists = imReplyLists.stream().sorted(Comparator.comparing(ImReplyListModel::getLatestDate).reversed())
                .collect(Collectors.toList());
        List<ImReplyListVo> imReplyListVoList = JsonUtil.getJsonToList(imReplyLists, ImReplyListVo.class);
        ListVO listVO = new ListVO();
        listVO.setList(imReplyListVoList);
        return ActionResult.success(listVO);
    }
    /**
     * 删除聊天记录
     *
     * @return
     */
    @ApiOperation("删除聊天记录")
    @DeleteMapping("/deleteChatRecord/{id}")
    public ActionResult deleteChatRecord(@PathVariable("id") String id){
        imContentService.deleteChatRecord(userProvider.get().getUserId(),id);
        return ActionResult.success("");
    }
    /**
     * 移除会话列表
     *
     * @return
     */
    @ApiOperation("移除会话列表")
    @DeleteMapping("/relocation/{id}")
    public ActionResult relocation(@PathVariable("id") String id){
        imReplyService.relocation(userProvider.get().getUserId(),id);
        return ActionResult.success("");
    }

}

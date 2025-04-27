package scip.message.controller;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import scip.base.ActionResult;
import scip.base.Pagination;
import scip.base.UserInfo;
import scip.base.service.DictionaryDataService;
import scip.base.service.DictionaryTypeService;
import scip.base.vo.PaginationVO;
import scip.engine.FlowTaskApi;
import scip.engine.service.FlowTaskNodeService;
import scip.engine.service.FlowTaskOperatorService;
import scip.exception.DataException;
import scip.message.NoticeApi;
import scip.message.entity.MessageEntity;
import scip.message.entity.MessageReceiveEntity;
import scip.message.model.*;
import scip.message.service.MessageService;
import scip.message.service.MessagereceiveService;
import scip.message.service.UserDeviceService;
import scip.message.util.unipush.UinPush;
import scip.permission.UserApi;
import scip.permission.entity.UserEntity;
import scip.util.JsonUtil;
import scip.util.JsonUtilEx;
import scip.util.StringUtil;
import scip.util.UserProvider;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统公告
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Slf4j
@Api(tags = "系统公告", description = "Message")
@RestController
@RequestMapping
public class NoticeController implements NoticeApi {

    @Autowired
    DictionaryTypeService dictionaryTypeService;
    @Autowired
    DictionaryDataService dictionaryDataService;
    @Autowired
    private MessageService messageService;
    @Autowired
    private MessagereceiveService messagereceiveService;
    @Autowired
    private FlowTaskNodeService flowTaskNodeService;
    @Autowired
    private FlowTaskOperatorService flowTaskOperatorService;

    @Autowired
    private UserApi usersApi;
    @Autowired
    private UinPush uinPush;
    @Autowired
    private UserDeviceService userDeviceService;

    @Autowired
    private UserProvider userProvider;
    @Resource
    private FlowTaskApi flowTaskApi;


    /**
     * 列表（通知公告）
     *
     * @param pagination
     * @return
     */
    @ApiOperation("获取系统公告列表（带分页）")
    @GetMapping("/Notice")
    public ActionResult NoticeList(Pagination pagination) {
        List<MessageEntity> list = messageService.getNoticeList(pagination);
        List<UserEntity> userList = usersApi.getUserName(list.stream().map(MessageEntity::getCreatorUser).collect(Collectors.toList()));
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        List<MessageNoticeVO> voList = JsonUtil.getJsonToList(list, MessageNoticeVO.class);
        voList.forEach(t -> {
            UserEntity user = userList.stream().filter(ul -> ul.getId().equals(t.getCreatorUser())).findFirst().orElse(null);
            if(!ObjectUtils.isEmpty(user)){
                t.setCreatorUser(user != null ? user.getRealName() + "/" + user.getAccount() : "");
                if (ObjectUtils.isEmpty(t.getEnabledMark()) || t.getEnabledMark() == 1) {
                    t.setReleaseTime(t.getLastModifyTime());
                    UserEntity entity = usersApi.getInfoById(t.getLastModifyUserId());
                    t.setReleaseUser(entity != null ? entity.getRealName() + "/" + entity.getAccount() : "");
                }
            }

        });
        return ActionResult.page(voList, paginationVO);
    }

    /**
     * 添加系统公告
     *
     * @param noticeCrForm 实体对象
     * @return
     */
    @ApiOperation("添加系统公告")
    @PostMapping
    public ActionResult create(@RequestBody @Valid NoticeCrForm noticeCrForm) {
        UserInfo userInfo = userProvider.get();
        MessageEntity entity = JsonUtil.getJsonToBean(noticeCrForm, MessageEntity.class);
        entity.setTenantId(userInfo.getTenantId());
        messageService.create(entity);
        return ActionResult.success("新建成功");
    }

    /**
     * 修改系统公告
     *
     * @param id            主键值
     * @param messageUpForm 实体对象
     * @return
     */
    @ApiOperation("修改系统公告")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid NoticeUpForm messageUpForm) {
        MessageEntity entity = JsonUtil.getJsonToBean(messageUpForm, MessageEntity.class);
        boolean flag = messageService.update(id, entity);
        if (flag == false) {
            return ActionResult.fail("更新失败，数据不存在");
        }
        return ActionResult.success("更新成功");
    }

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取/查看系统公告信息")
    @GetMapping("/{id}")
    public ActionResult Info(@PathVariable("id") String id) throws DataException {
        MessageEntity entity = messageService.getInfo(id);
        NoticeInfoVO vo = null;
        if (entity != null) {
            UserEntity info = usersApi.getInfoById(entity.getCreatorUser());
            entity.setCreatorUser(info != null ? info.getRealName() + "/" + info.getAccount() : "");
            vo = JsonUtilEx.getJsonToBeanEx(entity, NoticeInfoVO.class);
            vo.setReleaseUser(entity.getCreatorUser());
            vo.setReleaseTime(entity.getLastModifyTime() != null ? entity.getLastModifyTime().getTime() : null);
            UserEntity userEntity = usersApi.getInfoById(entity.getLastModifyUserId());
            if (userEntity != null && StringUtil.isNotEmpty(userEntity.getId())) {
                String realName = userEntity.getRealName();
                String account = userEntity.getAccount();
                if (StringUtil.isNotEmpty(realName)) {
                    vo.setReleaseUser(realName + "/" + account);
                }
            }
        }
        return ActionResult.success(vo);
    }

    /**
     * 删除
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("删除系统公告")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) {
        MessageEntity entity = messageService.getInfo(id);
        if (entity != null) {
            messageService.delete(entity);
            return ActionResult.success("删除成功");
        }
        return ActionResult.fail("删除失败，数据不存在");
    }

    /**
     * 发布公告
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("发布系统公告")
    @PostMapping("/{id}/Actions/Release")
    public ActionResult Release(@PathVariable("id") String id) {
        MessageEntity entity = messageService.getInfo(id);
        if (entity != null) {
            List<String> userIds = null;
            if (StringUtil.isNotEmpty(entity.getToUserIds())) {
                userIds = Arrays.asList(entity.getToUserIds().split(","));
            } else {
                userIds = usersApi.getListId();
            }
            List<String> userIdList = usersApi.getUserIdList(userIds);
            if (messageService.sentNotice(userIdList, entity)) {
                if(userIds != null && userIds.size()>0) {
                    for (String userId : userIds) {
                        List<String> cidList = userDeviceService.getCidList(userId);
                        if(cidList != null && cidList.size()>0){
                            JSONObject jsonObject = new JSONObject();
                            jsonObject.put("type","1");
                            jsonObject.put("id",entity.getId());
                            jsonObject.put("title",entity.getTitle());
                            String text = JSONObject.toJSONString(jsonObject);
                            byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
                            text = Base64.getEncoder().encodeToString(bytes);
                            uinPush.sendUniPush(cidList, entity.getTitle(), "你有一条公告消息", "1", text);
                        }
                    }
                }
                return ActionResult.success("发布成功");
            }
            return ActionResult.fail("发布失败");
        }
        return ActionResult.fail("发布失败");
    }

    /**
     * 发布工作流消息
     *
     * @return
     */
    @ApiOperation("发布工作流消息")
    @GetMapping("/flow/sentMessage")
    public ActionResult sentMessage(List<String> toUserIds, String title, String bodyText) {
        messageService.sentMessage(toUserIds,title,bodyText);
        return ActionResult.fail("发布成功");
    }
//=======================================站内消息、消息中心=================================================

    /**
     * 根据业务类型获取消息中心列表
     * @return
     */
    @ApiOperation("新加消息中心首页未读消息")
    @GetMapping("/noticeCenter/{dictionaryTypeCode}")
    public List<NoticeCenterVO> noticeCenter(
            @PathVariable("dictionaryTypeCode") String dictionaryTypeCode,
            @RequestParam("userId") String userId) {
        List<NoticeCenterVO> listVO = messageService.getNoticeCenter(dictionaryTypeCode, userId);
        return listVO;
    }

    /**
     * 获取消息中心数量
     * @return
     */
    @ApiOperation("获取消息中心数量")
    @GetMapping("/noticeNum/{dictionaryTypeCode}")
    public NoticeCenterNmVO noticeNum(
            @PathVariable("dictionaryTypeCode") String dictionaryTypeCode,
            @RequestParam("userId") String userId) {
        NoticeCenterNmVO result = messageService.getNoticeNum(dictionaryTypeCode, userId);
        return result;
    }

    /**
     * 获取消息中心数量
     * @return
     */
    @ApiOperation("获取消息中心明细数量")
    @GetMapping("/noticeDetailNum/{dictionaryTypeCode}/{code}")
    public NoticeCenterNmVO noticeDetailNum(@PathVariable("dictionaryTypeCode") String dictionaryTypeCode,
                                                         @PathVariable("code") String code,
                                                         @RequestParam("userId") String userId) {
        NoticeCenterNmVO result = messageService.noticeDetailNum(dictionaryTypeCode, code, userId);
        return result;
    }

    /**
     * 根据流程经办id更新消息表为已阅读
     * @return
     */
    @ApiOperation("获取消息中心明细数量")
    @PostMapping("/toReadNotice/{taskOperatorId}")
    public void toReadNotice(@PathVariable("taskOperatorId") String taskOperatorId){
        UserInfo userInfo = userProvider.get();
        messageService.toReadNotice(taskOperatorId, userInfo);
    }

    /**
     * 根据业务类型获取消息中心列表
     * @param pagination
     * @return
     */
    @ApiOperation("消息中心列表消息明细")
    @PostMapping("/noticeList")
    public synchronized List<NoticeDetailVO> noticeList(@RequestBody PaginationMessage pagination) {
        String userId = pagination.getUserId();
        //type  toDo待办 doRead待阅 notice通知
        List<NoticeDetailVO> noticeDetailVOList;
        if(pagination.getType().equals("toDo")){
            noticeDetailVOList = messageService.getToDoNoticeDetail(pagination, userId);
        }else{
            noticeDetailVOList = messageService.getDoReadAndNoticeDetail(pagination, userId);
        }
        return noticeDetailVOList;
    }

    @Override
    @PostMapping("/doReadForMobile")
    public void doReadForMobile(PaginationMessage pagination) {
        String userId = pagination.getUserId();
        //type  toDo待办 doRead待阅 notice通知
        List<NoticeDetailVO> noticeDetailVOList = new ArrayList<>();
        if(pagination.getType().equals("toDo")){
            /**
             * 暂时用不到
             * 没有实现
             */
            noticeDetailVOList = messageService.getToDoNoticeDetailWithoutPage(pagination, userId);
        }else{
            noticeDetailVOList = messageService.getDoReadAndNoticeDetailWithoutPage(pagination, userId);
        }
        List<String> messageIds = new ArrayList<>();
        for(NoticeDetailVO noticeDetailVO : noticeDetailVOList) {
            if(noticeDetailVO.getId() != null) {
                messageIds.add(noticeDetailVO.getId());
            }
        }
        messageService.messageRead(messageIds);
    }

    /**
     * 获取消息中心列表
     *
     * @param pagination
     * @return
     */
    @ApiOperation("列表（通知公告/系统消息/私信消息）")
    @GetMapping
    public ActionResult messageList(PaginationMessage pagination) {
        List<MessageEntity> list = messageService.getMessageList1(pagination, pagination.getType(), pagination.getIsRead());
        List<UserEntity> userList = usersApi.getUserName(list.stream().map(t -> t.getCreatorUser()).collect(Collectors.toList()));
        List<MessageInfoVO> listVO = JsonUtil.getJsonToList(list, MessageInfoVO.class);
        listVO.forEach(t -> {
            UserEntity user = userList.stream().filter(ul -> ul.getId().equals(t.getCreatorUser())).findFirst().orElse(null);
            if (user != null) {
                t.setCreatorUser(user.getRealName() + "/" + user.getAccount());
                t.setReleaseTime(t.getLastModifyTime());
                UserEntity entity = usersApi.getInfoById(t.getLastModifyUserId());
                t.setReleaseUser(entity != null ? entity.getRealName() + "/" + entity.getAccount() : "");
            }
        });
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        return ActionResult.page(listVO, paginationVO);
    }

    /**
     * 读取消息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("读取消息")
    @GetMapping("/ReadInfo/{id}")
    public ActionResult readInfo(@PathVariable("id") String id) throws DataException {
        MessageEntity entity = messageService.getInfo(id);
        if (entity != null) {
            MessageReceiveEntity receive = messageService.messageRead(id);
            UserEntity user = usersApi.getInfoById(entity.getCreatorUser());
            entity.setCreatorUser(user != null ? user.getRealName() + "/" + user.getAccount() : "");
            entity.setBodyText(entity.getBodyText());
            if (entity.getType() == 2) {
                entity.setBodyText(receive.getBodyText());
            }
        }
        NoticeInfoVO vo = JsonUtilEx.getJsonToBeanEx(entity, NoticeInfoVO.class);
        vo.setReleaseTime(entity.getLastModifyTime() != null ? entity.getLastModifyTime().getTime() : null);
        UserEntity info = usersApi.getInfoById(entity.getLastModifyUserId());
        vo.setReleaseUser(info != null ? info.getRealName() + "/" + info.getAccount() : "");
        return ActionResult.success(vo);
    }


    /**
     * 全部已读
     *
     * @return
     */
    @ApiOperation("全部已读")
    @PostMapping("/Actions/ReadAll")
    public ActionResult allRead(@RequestBody PaginationMessage pagination) {
        List<MessageEntity> list = messageService.getMessageList3(pagination, pagination.getType(),null,pagination.getIsRead());
        if(list != null && list.size()>0) {
            List<MessageEntity> unReadList = list.stream().filter(t->t.getIsRead()!=1).collect(Collectors.toList());
            if(unReadList != null && unReadList.size()>0) {
                List<String> idList = list.stream().map(t -> t.getId()).collect(Collectors.toList());
                messageService.messageRead(idList);
                return ActionResult.success("操作成功");
            }else {
                return ActionResult.fail("暂无未读消息");
            }
        }else {
            return ActionResult.fail("暂无未读消息");
        }
    }

    /**
     * 删除记录
     *
     * @return
     */
    @ApiOperation("删除消息")
    @GetMapping("/Record")
    public ActionResult deleteRecord(@RequestBody MessageRecordForm recordForm) {
        String[] id = recordForm.getIds().split(",");
        List<String> list = Arrays.asList(id);
        messageService.deleteRecord(list);
        return ActionResult.success("删除成功");
    }

    /**
     * 列表（通知公告）
     *
     * @return
     */
    @Override
    @GetMapping("/GetNoticeList")
    public List<MessageEntity> getNoticeList(){
        return messageService.getDashboardNoticeList();
    }

    /**
     * 发送消息
     * @param sentMessageModel
     * @return
     */
    @Override
    @PostMapping("/SentMessage")
    public void sentMessage(@RequestBody SentMessageModel sentMessageModel){
        messageService.sentMessage(sentMessageModel.getToUserIds(),sentMessageModel.getTitle(),sentMessageModel.getBodyText());
    }

    /**
     * 获取当前用户的维度未读数据
     * @param
     * @return
     */
    @Override
    @PostMapping("/getDashboardUnReadNoticeList")
    public List<MessageEntity> getDashboardUnReadNoticeList(){
        return messageService.getDashboardUnReadNoticeList();
    }

}

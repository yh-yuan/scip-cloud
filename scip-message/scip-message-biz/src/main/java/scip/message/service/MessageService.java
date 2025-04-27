package scip.message.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.Pagination;
import scip.base.UserInfo;
import scip.message.entity.MessageEntity;
import scip.message.entity.MessageReceiveEntity;
import scip.message.model.*;

import java.util.List;
import java.util.Map;

/**
 * 消息实例
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface MessageService extends IService<MessageEntity> {

    /**
     * 列表（通知公告）
     *
     * @param pagination
     * @return
     */
    List<MessageEntity> getNoticeList(Pagination pagination);

    /**
     * 列表（通知公告）
     *
     * @return
     */
    List<MessageEntity> getNoticeList();

    /**
     * 列表（通知公告）
     * 门户专用
     *
     * @return
     */
    List<MessageEntity> getDashboardNoticeList();

    /**
     * 列表（通知公告/系统消息/私信消息）
     *
     * @param pagination
     * @param type       类别
     * @return
     */
    List<MessageEntity> getMessageList1(Pagination pagination, String type, String isRead);

    /**
     * 获取全部数据
     *
     * @param pagination
     * @param type       类别
     * @return
     */
    List<MessageEntity> getMessageList3(Pagination pagination, String type, String user,String isRead);

    /**
     * 列表（通知公告/系统消息/私信消息）
     *
     * @param pagination
     * @param type       类别
     * @return
     */
    List<MessageEntity> getMessageList(Pagination pagination, String type,String userId);

    /**
     * 列表（通知公告/系统消息/私信消息）
     *
     * @param pagination
     * @return
     */
    List<MessageEntity> getMessageList(Pagination pagination);

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    MessageEntity getInfo(String id);

    /**
     * 默认消息
     * @param type 类别:1-通知公告/2-系统消息
     * @return
     */
    MessageEntity getInfoDefault(int type);

    /**
     * 删除
     *
     * @param entity 实体对象
     */
    void delete(MessageEntity entity);

    /**
     * 创建
     *
     * @param entity 实体对象
     */
    void create(MessageEntity entity);

    /**
     * 更新
     *
     * @param entity 实体对象
     * @return
     */
    boolean update(String id, MessageEntity entity);

    /**
     * 消息已读（单条）
     *
     * @param messageId 消息主键
     */
    MessageReceiveEntity messageRead(String messageId);

    /**
     * 消息已读（全部）
     */
    void messageRead(List<String> idList);

    /**
     * 删除记录
     *
     * @param messageIds 消息Id
     */
    void deleteRecord(List<String> messageIds);

    /**
     * 获取未读数量（含 通知公告、系统消息）
     *
     * @param userId 用户主键
     * @return
     */
    int getUnreadCount(String userId);

    /**
     * 获取公告未读数量
     *
     * @param userId 用户主键
     * @return
     */
    int getUnreadNoticeCount(String userId);

    /**
     * 获取消息未读数量
     *
     * @param userId 用户主键
     * @return
     */
    int getUnreadMessageCount(String userId);

    /**
     * 发送公告
     *
     * @param toUserIds 发送用户
     * @param entity    消息信息
     */
    boolean sentNotice(List<String> toUserIds, MessageEntity entity);

    /**
     * 发送消息
     *
     * @param toUserIds 发送用户
     * @param title     标题
     */
    void sentMessage(List<String> toUserIds, String title);

    /**
     * 发送消息
     *
     * @param toUserIds 发送用户
     * @param title     标题
     * @param bodyText  内容
     */
    void sentMessage(List<String> toUserIds, String title, String bodyText);

    /**
     * 发送消息
     *  @param toUserIds  发送用户
     * @param title      标题
     * @param bodyText   内容
     * @param contentMsg 站内信息
     * @param userInfo
     */
    void sentMessage(List<String> toUserIds, String title, String bodyText, Map<String, String> contentMsg, UserInfo userInfo);

    /**
     * 发送消息
     *
     * @param toUserIds 发送用户
     * @param title     标题
     * @param bodyText  内容
     */
    void sentMessage(List<String> toUserIds, String title, String bodyText, UserInfo userInfo);

    /**
     * 发送消息
     *
     * @param sentMessageForm  内容
     */
    boolean sentMessageByMessageType(SentMessageForm sentMessageForm);

    /**
     * 列表（通知公告/系统消息/私信消息）
     * @return
     */
//    List<MessageEntity> getNoticeList(Pagination pagination, String type, UserInfo user);

    /**
     * 根据业务类型获取消息中心列表
     * @return
     */
    List<NoticeCenterVO> getNoticeCenter(String dictionaryTypeCode,  String userId);

    /**
     * 消息中心数量
     * @return
     */
    NoticeCenterNmVO getNoticeNum(String dictionaryTypeCode,  String userId);

    NoticeCenterNmVO noticeDetailNum(String dictionaryTypeCode, String code,  String userId);

    void toReadNotice(String taskOperatorId, UserInfo userInfo);

    /**
     * 根据业务类型获取待办消息中心列表
     * @param pagination
     * @return
     */
    List<NoticeDetailVO> getToDoNoticeDetail(PaginationMessage pagination,  String userId);

    List<NoticeDetailVO> getToDoNoticeDetailWithoutPage(PaginationMessage pagination,  String userId);
    /**
     * 根据业务类型获取消息中心列表
     * @param pagination
     * @return
     */
    List<NoticeDetailVO> getDoReadAndNoticeDetail(PaginationMessage pagination,  String userId);

    List<NoticeDetailVO> getDoReadAndNoticeDetailWithoutPage(PaginationMessage pagination,  String userId);

    List<MessageEntity> getMessageList(Map<String, String> map);

    /**
     * *   发送消息
     * @param flowMessageModel 发送体
     */
    void sentMessage(String flowMessageModel);

    /**
     * 获取当前用户的维度未读数据
     */
    List<MessageEntity> getDashboardUnReadNoticeList();

}

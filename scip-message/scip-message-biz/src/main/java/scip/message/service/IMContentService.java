package scip.message.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.PageModel;
import scip.message.entity.IMContentEntity;
import scip.message.model.IMUnreadNumModel;
import scip.message.model.imrecord.PaginationImRecordModel;

import java.util.List;

/**
 * 聊天内容
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface IMContentService extends IService<IMContentEntity> {

    /**
     * 获取消息列表
     *
     * @param sendUserId    发送者
     * @param receiveUserId 接收者
     * @param pageModel
     * @return
     */
    List<IMContentEntity> getMessageList(String sendUserId, String receiveUserId, PageModel pageModel);

    /**
     * 获取消息列表
     *
     * @param imRecordModel
     * @return
     */
    List<IMContentEntity> getMessageList(PaginationImRecordModel imRecordModel);

    /**
     * 获取未读消息
     *
     * @param receiveUserId 接收者
     * @return
     */
    List<IMUnreadNumModel> getUnreadList(String receiveUserId);

    /**
     * 获取未读消息
     *
     * @param receiveUserId 接收者
     * @return
     */
    int getUnreadCount(String sendUserId, String receiveUserId);

    /**
     * 发送消息
     *
     * @param sendUserId    发送者
     * @param receiveUserId 接收者
     * @param message       消息内容
     * @param messageType   消息类型
     * @return
     */
    void sendMessage(String sendUserId, String receiveUserId, String message, String messageType);

    /**
     * 已读消息
     *
     * @param sendUserId    发送者
     * @param receiveUserId 接收者
     * @return
     */
    void readMessage(String sendUserId, String receiveUserId);

    /**
     * 删除聊天记录
     *
     * @return
     */
    boolean deleteChatRecord(String sendUserId, String receiveUserId);

}

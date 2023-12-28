package scip.message.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.message.entity.ImReplyEntity;
import scip.message.model.ImReplyListModel;

import java.util.List;

/**
 * 聊天会话
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface ImReplyService extends IService<ImReplyEntity> {

    /**
     * 获取消息会话列表
     *
     * @return
     */
    List<ImReplyEntity> getList();

    /**
     * 保存聊天会话
     *
     * @param entity
     * @return
     */
    boolean savaImReply(ImReplyEntity entity);

    /**
     * 获取聊天会话列表
     *
     * @return
     */
    List<ImReplyListModel> getImReplyList();

    /**
     * 移除聊天会话列表
     *
     * @return
     */
    boolean relocation(String sendUserId,String receiveUserId);


}

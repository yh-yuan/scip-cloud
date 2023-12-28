package scip.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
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
public interface ImReplyMapper extends BaseMapper<ImReplyEntity> {

    /**
     * 聊天会话列表
     * @return
     */
    List<ImReplyListModel> getImReplyList();

}

package scip.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import scip.message.entity.MessageEntity;
import scip.message.model.MessageReceiveModel;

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
public interface MessageMapper extends BaseMapper<MessageEntity> {

    List<MessageEntity> getMessageList(@Param("map") Map<String, String> map);

    List<MessageEntity> getMessageReceivePage(@Param("messageReceiveModel") MessageReceiveModel messageReceiveModel);

    List<MessageEntity> getMessageReceiveList(@Param("messageReceiveModel") MessageReceiveModel messageReceiveModel);

    int getUnreadNoticeCount(@Param("userId") String userId);

    int getUnreadMessageCount(@Param("userId") String userId);

    List<MessageEntity> getInfoDefault(@Param("type") int type);
}

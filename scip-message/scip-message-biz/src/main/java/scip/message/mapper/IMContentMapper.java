package scip.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import scip.message.entity.IMContentEntity;
import scip.message.model.IMUnreadNumModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 聊天内容
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface IMContentMapper extends BaseMapper<IMContentEntity> {

    List<IMUnreadNumModel> getUnreadList(@Param("receiveUserId") String receiveUserId);

    List<IMUnreadNumModel> getUnreadLists(@Param("receiveUserId") String receiveUserId);

    int readMessage(@Param("map") Map<String, String> map);
}


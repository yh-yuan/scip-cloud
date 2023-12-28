package scip.message.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.message.entity.MessageReceiveEntity;
import scip.message.mapper.MessagereceiveMapper;
import scip.message.service.MessagereceiveService;
import org.springframework.stereotype.Service;


/**
 * 消息接收 服务实现类
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Service
public class MessagereceiveServiceImpl extends ServiceImpl<MessagereceiveMapper, MessageReceiveEntity> implements MessagereceiveService {

}

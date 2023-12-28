package scip.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.mapper.EmailSendMapper;
import scip.service.EmailSendService;
import scip.model.entity.EmailSendEntity;
import org.springframework.stereotype.Service;


/**
 * 邮件发送
 *
 * @copyright 上海建科
 * @author scip开发平台组
 *
 */
@Service
public class EmailSendServiceImpl extends ServiceImpl<EmailSendMapper, EmailSendEntity> implements EmailSendService {

}

package scip.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.base.entity.EmailConfigEntity;
import scip.mapper.EmailConfigMapper;
import scip.service.EmailConfigService;
import org.springframework.stereotype.Service;


/**
 * 邮件配置
 *
 * @copyright 上海建科
 * @author scip开发平台组
 *
 */
@Service
public class EmailConfigServiceImpl extends ServiceImpl<EmailConfigMapper, EmailConfigEntity> implements EmailConfigService {

}

package scip.base.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.base.mapper.CheckLoginMapper;
import scip.base.service.CheckLoginService;
import scip.base.entity.EmailConfigEntity;
import scip.base.model.MailAccount;
import scip.base.util.EmailCheckUtil;
import scip.util.type.StringNumber;
import org.springframework.stereotype.Service;
/**
 * 邮箱验证业务接口实现类
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Service
public class CheckLoginServiceImpl extends ServiceImpl<CheckLoginMapper,EmailConfigEntity> implements CheckLoginService {
    @Override
    public String checkLogin(EmailConfigEntity configEntity) {
        MailAccount mailAccount = new MailAccount();
        mailAccount.setAccount(configEntity.getAccount());
        mailAccount.setPassword(configEntity.getPassword());
        mailAccount.setPop3Host(configEntity.getPop3Host());
        mailAccount.setPop3Port(configEntity.getPop3Port());
        mailAccount.setSmtpHost(configEntity.getSmtpHost());
        mailAccount.setSmtpPort(configEntity.getSmtpPort());
        if (StringNumber.ONE.equals(String.valueOf(configEntity.getEmailSsl()))) {
            mailAccount.setSsl(true);
        } else {
            mailAccount.setSsl(false);
        }
        if (mailAccount.getSmtpHost() != null) {
            return EmailCheckUtil.checkConnected(mailAccount);
        }
        if (mailAccount.getPop3Host() != null) {
            return EmailCheckUtil.checkConnected(mailAccount);
        }
        return "false";
    }
}

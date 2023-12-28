package scip.base.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.entity.EmailConfigEntity;
/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface CheckLoginService extends IService<EmailConfigEntity> {
    /**
     * 邮箱验证
     *
     * @param configEntity
     * @return
     */
    String checkLogin(EmailConfigEntity configEntity);
}

package scip.base.fallback;

import scip.base.SmsModel;
import scip.base.SmsTemplateApi;
import scip.base.entity.SmsTemplateEntity;
import org.springframework.stereotype.Component;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Component
public class SmsTemplateApiFallback implements SmsTemplateApi {
    @Override
    public SmsModel getSmsConfig(String tenantId, String dbName, boolean isAssign) {
        return null;
    }

    @Override
    public SmsTemplateEntity getInfoById(String smsId, String tenantId, String dbName, boolean isAssign) {
        return null;
    }
}

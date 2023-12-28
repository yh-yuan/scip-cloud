package scip.base.fallback;

import scip.base.MessageTemplateApi;
import scip.base.entity.MessageTemplateEntity;
import org.springframework.stereotype.Component;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Component
public class MessageTemplateApiFallback implements MessageTemplateApi {
    @Override
    public MessageTemplateEntity getInfoById(String templateId) {
        return null;
    }
}

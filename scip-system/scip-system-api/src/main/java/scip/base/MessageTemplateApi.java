package scip.base;

import scip.base.entity.MessageTemplateEntity;
import scip.base.fallback.MessageTemplateApiFallback;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME, fallback = MessageTemplateApiFallback.class, path = "/MessageTemplate")
public interface MessageTemplateApi {
    /**
     * 通过模板id获取消息模板
     *
     * @param templateId
     * @return
     */
    @GetMapping("/getInfoById/{templateId}")
    MessageTemplateEntity getInfoById(@PathVariable("templateId") String templateId);
}

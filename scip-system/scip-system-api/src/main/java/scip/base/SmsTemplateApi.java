package scip.base;

import scip.base.entity.SmsTemplateEntity;
import scip.base.fallback.SmsTemplateApiFallback;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME, fallback = SmsTemplateApiFallback.class, path = "/SmsTemplate")
public interface SmsTemplateApi {
    /**
     * 获取短信模板配置
     *
     * @return
     */
    @GetMapping("/getSmsConfig")
    SmsModel getSmsConfig(@RequestParam("tenantId") String tenantId, @RequestParam("dbName") String dbName, @RequestParam("isAssign") boolean isAssign);

    @GetMapping("/getInfoById/{smsId}")
    SmsTemplateEntity getInfoById(@PathVariable("smsId") String smsId, @RequestParam("tenantId") String tenantId, @RequestParam("dbName") String dbName, @RequestParam("isAssign") boolean isAssign);
}

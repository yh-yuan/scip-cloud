package scip.base;

import scip.exception.DataException;
import scip.utils.FeignName;
import scip.base.fallback.BillRuleApiFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 获取单据规则Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME , fallback = BillRuleApiFallback.class, path = "/BillRule")
public interface BillRuleApi {

    /**
     * 获取单据缓存
     * @param enCode
     * @return
     */
    @GetMapping("/useBillNumber/{enCode}")
    ActionResult useBillNumber(@PathVariable("enCode") String enCode);


    /**
     * 删除单据缓存
     * @param enCode
     * @return
     */
    @GetMapping("/getBillNumber/{enCode}")
    ActionResult<String> getBillNumber(@PathVariable("enCode") String enCode) throws DataException;

}

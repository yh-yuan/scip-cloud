package scip.base.fallback;

import scip.base.BillRuleApi;
import scip.base.ActionResult;
import scip.exception.DataException;
import org.springframework.stereotype.Component;

/**
 * 获取单据规则Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class BillRuleApiFallback implements BillRuleApi {

    @Override
    public ActionResult useBillNumber(String enCode) {
        return null;
    }

    @Override
    public ActionResult<String> getBillNumber(String enCode) throws DataException {
        return null;
    }
}

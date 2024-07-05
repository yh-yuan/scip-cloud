package scip.base.fallback;

import org.springframework.stereotype.Component;
import scip.base.ActionResult;
import scip.base.DictionaryTypeApi;
import scip.base.model.dictionarytype.DictionaryTypeCrForm;
import scip.base.model.dictionarytype.DictionaryTypeUpForm;
import scip.exception.DataException;

/**
 * 调用系统菜单Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class DictionaryTypeApiFallback implements DictionaryTypeApi {

    @Override
    public ActionResult treeView() {
        return null;
    }

    @Override
    public ActionResult selectorTreeView(String id) {
        return null;
    }

    @Override
    public ActionResult info(String id) throws DataException {
        return null;
    }

    @Override
    public ActionResult create(DictionaryTypeCrForm dictionaryTypeCrForm) {
        return null;
    }

    @Override
    public ActionResult update(String id, DictionaryTypeUpForm dictionaryTypeUpForm) {
        return null;
    }

    @Override
    public ActionResult delete(String id) {
        return null;
    }
}

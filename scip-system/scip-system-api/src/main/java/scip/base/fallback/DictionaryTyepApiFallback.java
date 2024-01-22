package scip.base.fallback;

import org.springframework.stereotype.Component;
import scip.base.ActionResult;
import scip.base.DictionaryTyepApi;
import scip.base.ModuleApi;
import scip.base.entity.ModuleEntity;
import scip.base.model.dictionarytype.DictionaryTypeCrForm;
import scip.base.model.dictionarytype.DictionaryTypeUpForm;
import scip.base.model.online.VisualMenuModel;
import scip.exception.DataException;

import java.util.ArrayList;
import java.util.List;

/**
 * 调用系统菜单Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class DictionaryTyepApiFallback implements DictionaryTyepApi {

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

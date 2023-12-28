package scip.base.fallback;

import scip.base.ModuleDataAuthorizeSchemeApi;
import scip.base.entity.ModuleDataAuthorizeSchemeEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Component
public class ModuleDataAuthorizeSchemeApiFallback implements ModuleDataAuthorizeSchemeApi {
    @Override
    public List<ModuleDataAuthorizeSchemeEntity> getList() {
        return new ArrayList<>();
    }
}

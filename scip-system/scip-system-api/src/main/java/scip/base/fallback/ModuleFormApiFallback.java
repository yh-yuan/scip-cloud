package scip.base.fallback;

import scip.base.ModuleFormApi;
import scip.base.entity.ModuleFormEntity;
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
public class ModuleFormApiFallback implements ModuleFormApi {
    @Override
    public List<ModuleFormEntity> getList() {
        return new ArrayList<>();
    }
}

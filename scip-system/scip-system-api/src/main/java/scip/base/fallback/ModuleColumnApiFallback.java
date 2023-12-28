package scip.base.fallback;

import scip.base.ModuleColumnApi;
import scip.base.entity.ModuleColumnEntity;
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
public class ModuleColumnApiFallback implements ModuleColumnApi {
    @Override
    public List<ModuleColumnEntity> getList() {
        return new ArrayList<>();
    }
}

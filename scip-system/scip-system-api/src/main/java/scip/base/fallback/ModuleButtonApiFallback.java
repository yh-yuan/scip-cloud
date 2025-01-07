package scip.base.fallback;

import scip.base.ModuleButtonApi;
import scip.base.entity.ModuleButtonEntity;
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
public class ModuleButtonApiFallback implements ModuleButtonApi {
    @Override
    public List<ModuleButtonEntity> getList() {
        return new ArrayList<>();
    }

    @Override
    public List<ModuleButtonEntity> getListByTenantId(String tenantId) {
        return new ArrayList<>();
    }
}

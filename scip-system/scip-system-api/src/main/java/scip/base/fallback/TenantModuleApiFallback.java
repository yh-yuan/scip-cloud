package scip.base.fallback;

import org.springframework.stereotype.Component;
import scip.base.ModuleApi;
import scip.base.TenantModuleApi;
import scip.base.entity.ModuleEntity;
import scip.base.model.online.VisualMenuModel;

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
public class TenantModuleApiFallback implements TenantModuleApi {
    @Override
    public List<ModuleEntity> getList() {
        return new ArrayList<>();
    }

    @Override
    public List<ModuleEntity> getList(String id) {
        return  new ArrayList<>();
    }

    @Override
    public List<ModuleEntity> getModuleList(String ModuleId) {
        return new ArrayList<>();
    }

    @Override
    public ModuleEntity getModuleByList(String moduleId) {
        return null;
    }

    @Override
    public Integer pubulish(VisualMenuModel visualMenuModel) {
        return 4;
    }
}

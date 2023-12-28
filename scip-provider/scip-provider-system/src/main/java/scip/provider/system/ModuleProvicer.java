package scip.provider.system;

import scip.base.entity.ModuleEntity;

import java.util.List;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface ModuleProvicer {
    /**
     * 列表
     *
     * @return
     */
    List<ModuleEntity> getList();

}

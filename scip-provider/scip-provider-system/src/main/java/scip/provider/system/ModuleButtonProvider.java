package scip.provider.system;

import scip.base.entity.ModuleButtonEntity;

import java.util.List;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface ModuleButtonProvider {

    /**
     * 列表
     *
     * @return
     */
    List<ModuleButtonEntity> getList();

}

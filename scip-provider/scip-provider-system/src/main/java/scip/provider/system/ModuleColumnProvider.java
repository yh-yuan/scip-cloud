package scip.provider.system;

import scip.base.entity.ModuleColumnEntity;

import java.util.List;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface ModuleColumnProvider {

    /**
     * 列表
     *
     * @return
     */
    List<ModuleColumnEntity> getList();

}

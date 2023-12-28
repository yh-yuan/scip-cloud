package scip.provider.system;

import scip.base.entity.ModuleDataAuthorizeSchemeEntity;

import java.util.List;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface ModuleDataAuthorizeSchemeProvider {

    /**
     * 列表
     *
     * @return
     */
    List<ModuleDataAuthorizeSchemeEntity> getList();

}

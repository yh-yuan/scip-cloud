package scip.base.model.module;

import scip.base.entity.*;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 系统菜单导出模型
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class ModuleExportModel {
    private ModuleEntity moduleEntity;

    private List<ModuleButtonEntity> buttonEntityList;
    private List<ModuleColumnEntity> columnEntityList;
    private List<ModuleFormEntity> formEntityList;
    private List<ModuleDataAuthorizeSchemeEntity> schemeEntityList;
    private List<ModuleDataAuthorizeEntity> authorizeEntityList;
}

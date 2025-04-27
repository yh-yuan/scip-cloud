package scip.base.util;

import lombok.Data;
import scip.base.UserInfo;
import scip.base.model.base.SystemBaeModel;
import scip.base.model.button.ButtonModel;
import scip.base.model.column.ColumnModel;
import scip.base.model.engineForm.EngineFormModel;
import scip.base.model.form.ModuleFormModel;
import scip.base.model.module.ModuleModel;
import scip.base.model.resource.ResourceModel;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Data
public class PermissionFutureUtil {

    private CompletableFuture<List<SystemBaeModel>> systemFuture;

    private CompletableFuture<List<ModuleModel>> moduleFuture;

    private CompletableFuture<List<ButtonModel>> buttonFuture;

    private CompletableFuture<List<ColumnModel>> columnFuture;

    private CompletableFuture<List<ResourceModel>> resourceFuture;

    private CompletableFuture<List<ModuleFormModel>> formsFuture;

    private CompletableFuture<List<EngineFormModel>> engineFormFuture;

}

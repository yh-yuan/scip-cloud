package scip.permission.model.authorize;


import scip.base.model.base.SystemBaeModel;
import scip.base.model.button.ButtonModel;
import scip.base.model.column.ColumnModel;
import scip.base.model.dictionarytype.DictionaryTypeVO;
import scip.base.model.engineForm.EngineFormModel;
import scip.base.model.form.ModuleFormModel;
import scip.base.model.module.ModuleModel;
import scip.base.model.land.ProjectModel;
import scip.base.model.resource.ResourceModel;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 权限集合模型
 */
@Data
public class AuthorizeVO implements Serializable {
    // 菜单
//    private List<MenuModel> menuList;
    // 功能
    private List<ModuleModel> moduleList;
    // 按钮
    private List<ButtonModel> buttonList;
    // 视图
    private List<ColumnModel> columnList;
    // 资源
    private List<ResourceModel> resourceList;
    //表单
    private List<ModuleFormModel> formsList;
    //流程表单
    private List<EngineFormModel> engineFormList;

    private List<ProjectModel> projectList;
    /**
     * 系统
     */
    private List<SystemBaeModel> systemList;

    /**
     * 系统
     */
    private List<DictionaryTypeVO> dictionaryList;

    public AuthorizeVO() {
    }

    public AuthorizeVO(List<ModuleModel> moduleList, List<ButtonModel> buttonList,
                       List<ColumnModel> columnList, List<ResourceModel> resourceList,
                       List<ModuleFormModel> formsList, List<EngineFormModel> engineFormList,
                       List<SystemBaeModel> systemList, List<DictionaryTypeVO> dictionaryList) {
        this.moduleList = moduleList;
        this.buttonList = buttonList;
        this.columnList = columnList;
        this.resourceList = resourceList;
        this.formsList = formsList;
        this.engineFormList = engineFormList;
        this.systemList = systemList;
        this.dictionaryList = dictionaryList;
    }

    public AuthorizeVO(List<ModuleModel> moduleList, List<ButtonModel> buttonList,
                       List<ColumnModel> columnList, List<ResourceModel> resourceList,
                       List<ModuleFormModel> formsList, List<EngineFormModel> engineFormList,
                       List<SystemBaeModel> systemList, List<ProjectModel> projectList, List<DictionaryTypeVO> dictionaryList) {
        this.moduleList = moduleList;
        this.buttonList = buttonList;
        this.columnList = columnList;
        this.resourceList = resourceList;
        this.formsList = formsList;
        this.engineFormList = engineFormList;
        this.systemList = systemList;
        this.projectList = projectList;
        this.dictionaryList = dictionaryList;

    }
}

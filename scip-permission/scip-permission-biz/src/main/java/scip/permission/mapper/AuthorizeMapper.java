package scip.permission.mapper;
import java.util.Collection;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import scip.base.model.base.SystemBaeModel;
import scip.base.model.dictionarydata.DictionaryDataInfoVO;
import scip.base.model.dictionarytype.DictionaryTypeVO;
import scip.base.model.engineForm.EngineFormModel;
import scip.base.model.form.ModuleFormModel;
import scip.base.model.land.ProjectModel;
import scip.permission.entity.AuthorizeEntity;
import scip.base.model.button.ButtonModel;
import scip.base.model.column.ColumnModel;
import scip.base.model.module.ModuleModel;
import scip.base.model.resource.ResourceModel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Mapper
public interface AuthorizeMapper extends BaseMapper<AuthorizeEntity> {


    List<ModuleModel> findModule(@Param("objectId") String objectId);

    List<ButtonModel> findButton(@Param("objectId") String objectId);

    List<ColumnModel> findColumn(@Param("objectId") String objectId);

    List<ResourceModel> findResource(@Param("objectId") String objectId);

    List<ModuleFormModel> findForms(@Param("objectId") String objectId);

    List<EngineFormModel> findEngineForm(@Param("objectId") String objectId);

    List<SystemBaeModel> findSystem(@Param("objectId") String objectId);

    List<ProjectModel> findProject(@Param("objectId") String objectId);

    List<ModuleModel> findModuleAdmin(@Param("mark") Integer mark);

    List<ButtonModel> findButtonAdmin(@Param("mark") Integer mark);

    List<ColumnModel> findColumnAdmin(@Param("mark") Integer mark);

    List<ResourceModel> findResourceAdmin(@Param("mark") Integer mark);

    List<ModuleFormModel> findFormsAdmin(@Param("mark") Integer mark);

    List<EngineFormModel> findEngineFormAdmin(@Param("mark") Integer mark);

    List<ProjectModel> findProjectAdmin(@Param("mark") Integer mark);

    void saveBatch(@Param("values") String values);

    int deleteByItemIdAndObjectIdInAndObjectType(@Param("itemId")String itemId,@Param("objectIdCollection")Collection<String> objectIdCollection,@Param("objectType")String objectType);

    void savaAuth(AuthorizeEntity authorizeEntity);

    List<ModuleModel> findModuleByTenant(@Param("objectId") String objectId,@Param("tenantId") String tenantId);

    List<ButtonModel> findButtonByTenant(@Param("objectId") String objectId,@Param("tenantId") String tenantId);

    List<ColumnModel> findColumnByTenant(@Param("objectId") String objectId,@Param("tenantId") String tenantId);

    List<ResourceModel> findResourceByTenant(@Param("objectId") String objectId,@Param("tenantId") String tenantId);

    List<ModuleFormModel> findFormsByTenant(@Param("objectId") String objectId,@Param("tenantId") String tenantId);

    List<SystemBaeModel> findSystemByTenant(@Param("objectId") String objectId,@Param("tenantId") String tenantId);

    List<ModuleModel> findModuleAdminByTenant(@Param("mark") String mark,@Param("tenantId") String tenantId);

    List<ButtonModel> findButtonAdminByTenant(@Param("mark") String mark,@Param("tenantId") String tenantId);

    List<ColumnModel> findColumnAdminByTenant(@Param("mark") String mark,@Param("tenantId") String tenantId);

    List<ResourceModel> findResourceAdminByTenant(@Param("mark") String mark,@Param("tenantId") String tenantId);

    List<ModuleFormModel> findFormsAdminByTenant(@Param("mark") String mark,@Param("tenantId") String tenantId);

    List<EngineFormModel> findEngineFormAdminByTenant(@Param("mark") String mark, @Param("tenantId") String tenantId);

    List<SystemBaeModel> findSystemAdminByTenant(@Param("mark") String mark,@Param("tenantId") String tenantId);

    List<DictionaryTypeVO> findDictionarytypeByTenant(@Param("mark") String mark, @Param("tenantId") String tenantId);

    List<DictionaryDataInfoVO> findDictionarydataByTenant(@Param("mark") String mark, @Param("tenantId") String tenantId);


//    List<ProjectModel> findProjectAdminByTenant(@Param("mark") Integer mark);

//    void updateModuleAdminByTenant(@Param("tenantId") String tenantId);
//
//    void updateButtonAdminByTenant(@Param("tenantId") String tenantId);
//
//    void updateColumnAdminByTenant(@Param("tenantId") String tenantId);
//
//    void updateResourceAdminByTenant(@Param("tenantId") String tenantId);
//
//    void updateFormsAdminByTenant(@Param("tenantId") String tenantId);
//
//    void updateSystemAdminByTenant(@Param("tenantId") String tenantId);
//
//    void updateDictionarytypeByTenant(@Param("tenantId") String tenantId);

    void updateByTenant(@Param("tableName") String tableName,@Param("tenantId") String tenantId);

    void updateDeleteMarkByTenant(@Param("tableName") String tableName,@Param("id") String id);

    void insertBatch(@Param("tableName") String tableName,@Param("list") List list);


}

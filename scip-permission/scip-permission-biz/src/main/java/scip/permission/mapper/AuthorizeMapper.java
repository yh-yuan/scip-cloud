package scip.permission.mapper;
import java.util.Collection;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import scip.base.model.base.SystemBaeModel;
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

    List<SystemBaeModel> findSystem(@Param("objectId") String objectId);

    List<ProjectModel> findProject(@Param("objectId") String objectId);

    List<ModuleModel> findModuleAdmin(@Param("mark") Integer mark);

    List<ButtonModel> findButtonAdmin(@Param("mark") Integer mark);

    List<ColumnModel> findColumnAdmin(@Param("mark") Integer mark);

    List<ResourceModel> findResourceAdmin(@Param("mark") Integer mark);

    List<ModuleFormModel> findFormsAdmin(@Param("mark") Integer mark);


    List<ProjectModel> findProjectAdmin(@Param("mark") Integer mark);

    void saveBatch(@Param("values") String values);

    int deleteByItemIdAndObjectIdInAndObjectType(@Param("itemId")String itemId,@Param("objectIdCollection")Collection<String> objectIdCollection,@Param("objectType")String objectType);

    void savaAuth(AuthorizeEntity authorizeEntity);
}

package scip.onlinedev.service;


import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.ActionResult;
import scip.base.entity.VisualdevEntity;
import scip.base.model.FormDataField;
import scip.base.model.VisualDevJsonModel;
import scip.exception.DataException;
import scip.exception.WorkFlowException;
import scip.model.flow.DataModel;
import scip.onlinedev.entity.VisualdevModelDataEntity;
import scip.onlinedev.model.*;

import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.List;
import java.util.Map;

/**
 *
 * 0代码功能数据表
 * 版本： V3.0.0
 * 版权： 上海建科
 * 作者： 管理员/admin
 * 日期： 2020-07-24 11:59
 */
public interface VisualdevModelDataService extends IService<VisualdevModelDataEntity> {

    /**
     * 获取表单主表属性下拉框
     * @return
     */
    List<FormDataField> fieldList(String id);

    /**
     * 弹窗数据分页
     * @param visualdevEntity
     * @param paginationModel
     * @return
     */
    List<Map<String,Object>> getPageList(VisualdevEntity visualdevEntity, PaginationModel paginationModel);

    List<VisualdevModelDataEntity> getList(String modelId);

    VisualdevModelDataEntity getInfo(String id);

    VisualdevModelDataInfoVO infoDataChange(String id, VisualdevEntity visualdevEntity) throws IOException, ParseException, DataException, SQLException;

    void delete(VisualdevModelDataEntity entity);

    boolean tableDelete(String id, VisualDevJsonModel visualDevJsonModel) throws Exception;

    ActionResult tableDeleteMore(List<String> id, VisualDevJsonModel visualDevJsonModel) throws Exception;

    List<Map<String, Object>> exportData(String[] keys, PaginationModelExport paginationModelExport, VisualDevJsonModel visualDevJsonModel) throws IOException, ParseException, SQLException, DataException;

    ActionResult visualCreate(VisualdevEntity visualdevEntity, DataModel dataModel) throws WorkFlowException;

    ActionResult visualUpdate(VisualdevEntity visualdevEntity, DataModel dataModel) throws WorkFlowException;
}

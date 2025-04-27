package scip.onlinedev.util;

import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import org.springframework.util.ObjectUtils;
import scip.base.ActionResult;
import scip.base.model.VisualDevJsonModel;
import scip.constant.MsgCode;
import scip.database.model.entity.DbLinkEntity;
import scip.base.util.VisualUtils;
import scip.database.util.ConnUtil;
import scip.database.util.DynamicDataSourceUtil;
import scip.exception.DataException;
import scip.mapper.FlowFormDataMapper;
import scip.model.visualJson.TableModel;
import scip.util.FlowFormDataUtil;
import lombok.Cleanup;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.mybatis.dynamic.sql.SqlTable;
import org.mybatis.dynamic.sql.delete.render.DeleteStatementProvider;
import org.mybatis.dynamic.sql.render.RenderingStrategies;
import org.mybatis.dynamic.sql.select.render.SelectStatementProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

/**
 * 处理在线开发新增更新操作
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Component
@Slf4j
public class OnlineDevDbUtil {

    @Autowired
    private FlowFormDataUtil flowDataUtil;
    @Autowired
    private FlowFormDataMapper flowFormDataMapper;


    /**
     * 删除有表单条数据
     * @param id
     * @param visualDevJsonModel
     * @return
     * @throws SQLException
     * @throws DataException
     */
    @DSTransactional
    public boolean deleteTable(String id, VisualDevJsonModel visualDevJsonModel, DbLinkEntity linkEntity) throws Exception {
        Integer primaryKeyPolicy = visualDevJsonModel.getFormData().getPrimaryKeyPolicy();
        boolean isSnowFlake = primaryKeyPolicy == 1;
        List<TableModel> tableModels = visualDevJsonModel.getVisualTables();
        //主表
        TableModel mainTableModel = tableModels.stream().filter(t -> "1".equals(t.getTypeId())).findFirst().orElse(null);
        String mainTable = mainTableModel.getTable();
        DynamicDataSourceUtil.switchToDataSource(linkEntity);
        try {
            @Cleanup Connection conn = ConnUtil.getConnOrDefault(linkEntity);
            //获取主键
            String pKeyName = flowDataUtil.getKey(conn, mainTable, primaryKeyPolicy);

            SelectStatementProvider queryMain = SqlBuilder.select(SqlTable.of(mainTable).allColumns()).from(SqlTable.of(mainTable))
                    .where(SqlTable.of(mainTable).column(pKeyName), SqlBuilder.isEqualTo(id)).build().render(RenderingStrategies.MYBATIS3);
            List<Map<String, Object>> mainMapList = flowFormDataMapper.selectManyMappedRows(queryMain);
            mainMapList = VisualUtils.toLowerKeyList(mainMapList);

            DeleteStatementProvider mainDelete = SqlBuilder.deleteFrom(SqlTable.of(mainTable))
                    .where(SqlTable.of(mainTable).column(pKeyName), SqlBuilder.isEqualTo(id)).build().render(RenderingStrategies.MYBATIS3);
            flowFormDataMapper.delete(mainDelete);
            if (mainMapList.size() > 0) {
                if (tableModels.size() > 1) {
                    //去除主表
                    tableModels.remove(mainTableModel);
                    for (TableModel table : tableModels) {
                        //主表字段
                        String relationField = isSnowFlake ? table.getRelationField() : "f_flowtaskid";
                        String relationFieldValue = mainMapList.get(0).get(relationField.toLowerCase()).toString();
                        //子表字段
                        String tableField = table.getTableField();
                        DeleteStatementProvider childDeleteProvider = SqlBuilder.deleteFrom(SqlTable.of(table.getTable()))
                                .where(SqlTable.of(table.getTable()).column(tableField), SqlBuilder.isEqualTo(relationFieldValue)).build().render(RenderingStrategies.MYBATIS3);
                        flowFormDataMapper.delete(childDeleteProvider);
                    }
                }
            }
        }finally {
            DynamicDataSourceUtil.clearSwitchDataSource();
        }
        return true;
    }

    /**
     * 删除有表多条数据
     * @param idList
     * @param visualDevJsonModel
     * @return
     * @throws SQLException
     * @throws DataException
     */
    @DSTransactional
    public ActionResult deleteTables(List<String> idList, VisualDevJsonModel visualDevJsonModel, DbLinkEntity linkEntity) throws Exception {

        List<TableModel> tableModels = visualDevJsonModel.getVisualTables();

        if (idList.size()==0){
            return ActionResult.fail(MsgCode.FA003.get());
        }

        TableModel tableModel = tableModels.stream().filter(t -> "1".equals(t.getTypeId())).findFirst().orElse(null);
        //取主表
        String mainTable = Optional.ofNullable(tableModel.getTable()).orElse("") ;
        //切换数据源
        try {
            DynamicDataSourceUtil.switchToDataSource(linkEntity);
            @Cleanup Connection conn = ConnUtil.getConnOrDefault(linkEntity);
            //获取主键
            String pKeyName = flowDataUtil.getKey(conn, mainTable,visualDevJsonModel.getFormData().getPrimaryKeyPolicy());

            //查询数据是否存在
            for (int i =0;i<idList.size();i++){
                String id = idList.get(i);
                SelectStatementProvider queryMain = SqlBuilder.select(SqlTable.of(mainTable).allColumns()).from(SqlTable.of(mainTable))
                    .where(SqlTable.of(mainTable).column(pKeyName), SqlBuilder.isEqualTo(id)).build().render(RenderingStrategies.MYBATIS3);
                List<Map<String, Object>> mainMapList =  flowFormDataMapper.selectManyMappedRows(queryMain);

                DeleteStatementProvider mainDelete = SqlBuilder.deleteFrom(SqlTable.of(mainTable))
                    .where(SqlTable.of(mainTable).column(pKeyName), SqlBuilder.isEqualTo(id)).build().render(RenderingStrategies.MYBATIS3);
                flowFormDataMapper.delete(mainDelete);

                if (mainMapList.size()>0){
                    //是否存在子表
                    if(tableModels.size()>1){
                        //去除主表
                        tableModels.remove(tableModel);
                        for (TableModel table : tableModels) {
                            //主表字段
                            String relationField = table.getRelationField();
                            String relationFieldValue = mainMapList.get(0).get(relationField.toLowerCase()).toString();
                            //子表字段
                            String tableField = table.getTableField();
                            DeleteStatementProvider childDeleteProvider = SqlBuilder.deleteFrom(SqlTable.of(table.getTable()))
                                .where(SqlTable.of(table.getTable()).column(tableField), SqlBuilder.isEqualTo(relationFieldValue)).build().render(RenderingStrategies.MYBATIS3);
                            flowFormDataMapper.delete(childDeleteProvider);
                        }
                    }
                }
            }
        } finally {
            DynamicDataSourceUtil.clearSwitchDataSource();
        }
        return ActionResult.success(MsgCode.SU003.get());
    }

    public Boolean getVersion(String table, DbLinkEntity linkEntity, Map dataMap,String id,Integer primaryKey) throws SQLException, DataException {
        boolean canUpdate = true;
        DynamicDataSourceUtil.switchToDataSource(linkEntity);
        try {
            @Cleanup Connection conn = ConnUtil.getConnOrDefault(linkEntity);
            String pKeyName = flowDataUtil.getKey(conn, table, primaryKey);
            SqlTable sqlTable = SqlTable.of(table);
            SelectStatementProvider render = SqlBuilder.select(sqlTable.column("f_version")).from(sqlTable).where(sqlTable.column(pKeyName), SqlBuilder.isEqualTo(id))
                    .and(sqlTable.column("f_version"), SqlBuilder.isEqualTo(dataMap.get("f_version"))).build().render(RenderingStrategies.MYBATIS3);
            List<Map<String, Object>> mapList = flowFormDataMapper.selectManyMappedRows(render);
            canUpdate = mapList.size() > 0;
        }finally {
            DynamicDataSourceUtil.clearSwitchDataSource();
        }
        return canUpdate;
    }

    /**
     * 返回主键名称
     *
     * @param conn
     * @param mainTable
     * @return
     */
    public String getKey(Connection conn, TableModel mainTable, Integer primaryKeyPolicy) throws SQLException {
        String pKeyName = "f_id";
        if(!ObjectUtils.isEmpty(mainTable) && !ObjectUtils.isEmpty(mainTable.getFields()) && mainTable.getFields().size()>0){
            // todo 查询到问题点是主键并非数据库第一个字段导致分配错误数据。从而显示了别的字段值
            pKeyName = mainTable.getFields().get(0).getField();
        }
        if (primaryKeyPolicy == 2) {
            pKeyName = "f_flowtaskid";
        } else {
            //catalog 数据库名
            String catalog = conn.getCatalog();
            @Cleanup ResultSet primaryKeyResultSet = conn.getMetaData().getPrimaryKeys(catalog, null, mainTable.getTable());
            while (primaryKeyResultSet.next()) {
                pKeyName = primaryKeyResultSet.getString("COLUMN_NAME");
            }
            primaryKeyResultSet.close();
        }
        return pKeyName;
    }
}

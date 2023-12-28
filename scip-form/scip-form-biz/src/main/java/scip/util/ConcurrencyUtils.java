package scip.util;

import scip.base.DataModelApi;
import scip.config.ConfigValueUtil;
import scip.database.constant.DbFieldConst;
import scip.database.model.dbfield.DbFieldModel;
import scip.database.model.dbtable.DbTableFieldModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ConcurrencyUtils {

    @Autowired
    private DataModelApi dbTableApi;
    @Autowired
    private ConfigValueUtil configValueUtil;

    //创建锁字段
    public void createVersion(String table, String linkId) throws Exception {
        DbTableFieldModel dbTableModel = dbTableApi.getDbTableModel(linkId, table);
        List<DbFieldModel> fieldList = dbTableModel.getDbFieldModelList();
        DbFieldModel dbFieldModel = fieldList.stream().filter(f -> f.getField().equalsIgnoreCase("f_version")).findFirst().orElse(null);
        boolean hasVersion = dbFieldModel != null;
        if (!hasVersion) {
            dbFieldModel = new DbFieldModel();
            dbFieldModel = getVersionDbFieldModel(dbFieldModel);
            List<DbFieldModel> fieldOneList = new ArrayList<>();
            fieldOneList.add(dbFieldModel);
            dbTableModel.setDbFieldModelList(fieldOneList);
            dbTableModel.setUpdateNewTable(table);
            dbTableModel.setUpdateOldTable(table);
            dbTableModel.setDbLinkId(linkId);
            dbTableApi.addField(dbTableModel);
        }
    }

    protected DbFieldModel getVersionDbFieldModel(DbFieldModel dbFieldModel) {
        dbFieldModel.setLength("20");
        dbFieldModel.setDataType("bigint");
        dbFieldModel.setField("f_version");
        dbFieldModel.setIsPrimaryKey(false);
        dbFieldModel.setNullSign("NULL");
        dbFieldModel.setComment("乐观锁");
        return dbFieldModel;
    }

    //创建flowTaskId
    public void createFlowTaskId(String table, String linkId) throws Exception {
        DbTableFieldModel dbTableModel = dbTableApi.getDbTableModel(linkId, table);
        List<DbFieldModel> fieldList = dbTableModel.getDbFieldModelList();
        DbFieldModel dbFieldModel = fieldList.stream().filter(f -> f.getField().equalsIgnoreCase("f_flowtaskid")).findFirst().orElse(null);
        boolean hasVersion = dbFieldModel != null;
        if (!hasVersion) {
            dbFieldModel = new DbFieldModel();
            dbFieldModel = getFlowTask(dbFieldModel);
            List<DbFieldModel> fieldOneList = new ArrayList<>();
            fieldOneList.add(dbFieldModel);
            dbTableModel.setDbFieldModelList(fieldOneList);
            dbTableModel.setUpdateNewTable(table);
            dbTableModel.setUpdateOldTable(table);
            dbTableModel.setDbLinkId(linkId);
            dbTableApi.addField(dbTableModel);
        }
    }

    protected DbFieldModel getFlowTask(DbFieldModel dbFieldModel) {
        dbFieldModel.setLength("50");
        dbFieldModel.setDataType("varchar");
        dbFieldModel.setField("f_flowtaskid");
        dbFieldModel.setIsPrimaryKey(false);
        dbFieldModel.setNullSign(DbFieldConst.NULL);
        dbFieldModel.setComment("应用id");
        return dbFieldModel;
    }

    /**
     * 创建租户id
     *
     * @param table
     * @param linkId
     * @throws Exception
     */
    public void createTenantId(String table, String linkId) throws Exception {
        DbTableFieldModel dbTableModel = dbTableApi.getDbTableModel(linkId, table);
        List<DbFieldModel> fieldList = dbTableModel.getDbFieldModelList();
        DbFieldModel dbFieldModel = fieldList.stream().filter(f -> f.getField().equalsIgnoreCase(configValueUtil.getMultiTenantColumn())).findFirst().orElse(null);
        boolean hasVersion = dbFieldModel != null;
        if (!hasVersion) {
            dbFieldModel = new DbFieldModel();
            dbFieldModel = getTenantId(dbFieldModel);
            List<DbFieldModel> fieldOneList = new ArrayList<>();
            fieldOneList.add(dbFieldModel);
            dbTableModel.setDbFieldModelList(fieldOneList);
            dbTableModel.setUpdateNewTable(table);
            dbTableModel.setUpdateOldTable(table);
            dbTableModel.setDbLinkId(linkId);
            dbTableApi.addField(dbTableModel);
        }
    }

    protected DbFieldModel getTenantId(DbFieldModel dbFieldModel) {
        dbFieldModel.setLength("50");
        dbFieldModel.setDataType("varchar");
        dbFieldModel.setField(configValueUtil.getMultiTenantColumn());
        dbFieldModel.setIsPrimaryKey(false);
        dbFieldModel.setNullSign(DbFieldConst.NULL);
        dbFieldModel.setComment("租户id");
        return dbFieldModel;
    }

}

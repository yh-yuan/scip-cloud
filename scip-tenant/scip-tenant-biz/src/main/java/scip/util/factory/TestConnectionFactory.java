package scip.util.factory;

import scip.model.TenantLinkModel;

import java.util.List;

public interface TestConnectionFactory {

    boolean testConnection(TenantLinkModel model);

    /**
     * 得到创库语句
     *
     * @param dbName
     * @param schema
     * @return
     */
    default String getTablesSQL(String dbName, String schema) {
        return "SELECT table_name as table_name, table_rows, data_length,table_comment FROM  INFORMATION_SCHEMA.TABLES WHERE  TABLE_SCHEMA = '" + dbName + "'";
    }

    default String getWhereSQL() {
        return " WHERE F_TenantId IS NULL";
    }

    default String getUpdateWhereSQL(String dbName) {
        return " WHERE F_TenantId = '" + dbName + "'";
    }

    /**
     * 拼接参数
     *
     * @param paramList
     * @param dataType 数据库参数类型
     * @param newId
     * @return
     */
    default List<Object> getValuesSQL(List<Object> paramList, String dataType, String newId) {
        paramList.add(newId);
        return paramList;
    }

    /**
     * 查询表字段信息
     * @param name
     * @param schema
     * @return
     */
    default String getSelectColumnSQL(String name, String catalog, String schema) {
        return "SELECT COLUMN_NAME,DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = '" + name + "' AND TABLE_SCHEMA = '" + catalog + "'" ;
    }

}

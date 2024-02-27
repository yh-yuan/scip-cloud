package scip.util.factory.strategy;

import scip.model.TenantLinkModel;
import scip.util.JdbcUtil;
import scip.util.ParamReplaceUtil;
import scip.util.factory.TestConnectionFactory;
import org.apache.commons.lang3.StringUtils;

/**
 * @author ：scip
 * @version: V3.1.0
 * @copyright scip
 * @date ：2022/4/11 9:49
 */
public class KingbaseTestConnectionStrategies implements TestConnectionFactory {

    public final static String DBTYPE = "kingbase";

    @Override
    public boolean testConnection(TenantLinkModel model) {
        String url = "";
        if (model != null) {
            if (StringUtils.isNotEmpty(model.getConnectionStr())) {
                url = model.getConnectionStr();
            } else {
                url = "jdbc:kingbase8://{host}:{port}/{dbname}?currentSchema={schema}";
                url = ParamReplaceUtil.replaceHost(url, model.getHost());
                url = ParamReplaceUtil.replacePort(url, model.getPort());
                url = ParamReplaceUtil.replaceDbname(url, model.getServiceName());
                url = ParamReplaceUtil.replaceSchema(url, model.getDbSchema());
            }
            return JdbcUtil.testConn("com.kingbase8.Driver", model.getUserName(), model.getPassword(), url);
        }
        return false;
    }

    @Override
    public String getTablesSQL(String dbName, String schema) {
        return "SELECT t.TABLE_NAME AS TABLE_NAME,c.COMMENTS AS COMMENTS FROM\n" +
                "information_schema.TABLES AS t\n" +
                "LEFT JOIN\n" +
                "(SELECT TABLE_NAME,COMMENTS FROM DBA_TAB_COMMENTS)AS c\n" +
                "ON\n" +
                "upper(t.TABLE_NAME) = upper(c.TABLE_NAME)\n" +
                "WHERE\n" +
                " TABLE_SCHEMA = '" + schema + "'";
    }

    @Override
    public String getSelectColumnSQL(String name, String catalog, String schema) {
        return "SELECT\n" +
                "\tcol.column_name AS COLUMN_NAME,\n" +
                "\tcol.udt_name AS  DATA_TYPE\n" +
                "FROM\n" +
                "\tinformation_schema.COLUMNS AS col\n" +
                "LEFT JOIN (\n" +
                "\tSELECT\n" +
                "\t\t\t\t\t* \n" +
                "\tFROM\n" +
                "    (SELECT *,oid AS pg_oid FROM pg_class WHERE relnamespace IN ( SELECT oid FROM pg_namespace WHERE nspname = '" + schema + "' )) AS pc\n" +
                "\tLEFT JOIN\n" +
                "\t  pg_attribute AS pat \n" +
                "\tON \n" +
                "\t\tpat.attrelid = pc.pg_oid\n" +
                "\tWHERE \n" +
                "\t\t\tpc.relname = '" + catalog + "'\n" +
                "\t) AS pa \n" +
                "ON \n" +
                "\tpa.attname = col.column_name \n" +
                "WHERE\n" +
                "\tcol.table_schema = '" + schema + "' \n" +
                "\tAND TABLE_NAME = '" + name + "'";
    }
}

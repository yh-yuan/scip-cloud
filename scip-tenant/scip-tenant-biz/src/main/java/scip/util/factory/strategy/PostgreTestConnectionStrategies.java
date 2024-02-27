package scip.util.factory.strategy;

import scip.model.TenantLinkModel;
import scip.util.JdbcUtil;
import scip.util.ParamReplaceUtil;
import scip.util.factory.TestConnectionFactory;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * @author ：scip
 * @version: V3.1.0
 * @copyright scip
 * @date ：2022/4/11 9:11
 */
public class PostgreTestConnectionStrategies implements TestConnectionFactory {

    public final static String DBTYPE = "postgre";

    @Override
    public boolean testConnection(TenantLinkModel model) {
        String url = "";
        if (model != null) {
            if (StringUtils.isNotEmpty(model.getConnectionStr())) {
                url = model.getConnectionStr();
            } else {
                url = "jdbc:postgresql://{host}:{port}/{dbname}";
                url = ParamReplaceUtil.replaceHost(url, model.getHost());
                url = ParamReplaceUtil.replacePort(url, model.getPort());
                url = ParamReplaceUtil.replaceDbname(url, model.getServiceName());
            }
            return JdbcUtil.testConn("org.postgresql.Driver", model.getUserName(), model.getPassword(), url);
        }
        return false;
    }

    @Override
    public String getTablesSQL(String dbName, String schema) {
        return "SELECT\n" +
                "        pg_tab.relname AS TABLE_NAME,\n" +
                "        CAST ( obj_description ( pg_tab.relfilenode, 'pg_class' ) AS VARCHAR ) AS COMMENT\n" +
                "FROM\n" +
                "        pg_tables pt\n" +
                "LEFT JOIN        \n" +
                "(SELECT \n" +
                "        * \n" +
                "FROM\n" +
                "        pg_class pc\n" +
                "LEFT JOIN \n" +
                "        pg_namespace pns\n" +
                "ON\n" +
                "          pns.oid = pc.relnamespace\n" +
                "WHERE\n" +
                "         pns.nspname = '" + schema + "') AS pg_tab\n" +
                "ON\n" +
                "        pt.tablename = pg_tab.relname\n" +
                "WHERE pt.schemaname = '" + schema + "'";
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

    @Override
    public List<Object> getValuesSQL(List<Object> paramList, String dataType, String newId) {
        if (dataType.equalsIgnoreCase("int4") || dataType.equalsIgnoreCase("int8")) {
            paramList.add(newId != null ? Integer.valueOf(newId) : null);
        } else {
            paramList.add(newId);
        }
        return paramList;
    }
}

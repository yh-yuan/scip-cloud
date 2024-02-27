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
 * @date ：2022/4/8 17:35
 */
public class DMTestConnectionStrategies implements TestConnectionFactory {

    @Override
    public boolean testConnection(TenantLinkModel model) {
        String url = "";
        if (model != null) {
            if (StringUtils.isNotEmpty(model.getConnectionStr())) {
                url = model.getConnectionStr();
            } else {
                url = "jdbc:dm://{host}:{port}/{schema}";
                url = ParamReplaceUtil.replaceHost(url, model.getHost());
                url = ParamReplaceUtil.replacePort(url, model.getPort());
                url = ParamReplaceUtil.replaceSchema(url, model.getDbSchema());
            }
            return JdbcUtil.testConn("dm.jdbc.driver.DmDriver", model.getUserName(), model.getPassword(), url);
        }
        return false;
    }

    @Override
    public String getTablesSQL(String dbName, String schema) {
        return "SELECT\n" +
                "ut.TABLE_NAME TABLE_NAME,utc.COMMENTS COMMENTS \n"  +
                "FROM ALL_TABLES AS ut\n" +
                "LEFT JOIN\n" +
                "all_tab_comments AS utc\n" +
                "ON\n" +
                "ut.TABLE_NAME = utc.TABLE_NAME AND ut.OWNER = utc.OWNER\n" +
                "WHERE ut.OWNER = '" + schema + "'\n" +
                "ORDER BY TABLE_NAME;";
    }

    @Override
    public String getSelectColumnSQL(String name, String catalog, String schema) {
        return "select distinct A.column_name AS TABLE_NAME, A.data_type AS DATA_TYPE from all_tab_columns A left join user_col_comments B on A.table_name=B.table_name AND A.column_name=B.column_name AND A.OWNER = B.OWNER where A.table_name = '" + name + "' AND A.OWNER = '" + schema + "'";
    }

}

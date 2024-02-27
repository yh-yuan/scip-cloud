package scip.util.factory.strategy;

import scip.model.TenantLinkModel;
import scip.util.DateUtil;
import scip.util.JdbcUtil;
import scip.util.ParamReplaceUtil;
import scip.util.factory.TestConnectionFactory;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * @author ：scip
 * @version: V3.1.0
 * @copyright scip
 * @date ：2022/4/11 9:52
 */
public class OracleTestConnectionStrategies implements TestConnectionFactory {
    @Override
    public boolean testConnection(TenantLinkModel model) {
        String url = "";
        if (model != null) {
            if (StringUtils.isNotEmpty(model.getConnectionStr())) {
                url = model.getConnectionStr();
            } else {
                url = "jdbc:oracle:thin:@//{host}:{port}/{schema}";
                url = ParamReplaceUtil.replaceHost(url, model.getHost());
                url = ParamReplaceUtil.replacePort(url, model.getPort());
                url = ParamReplaceUtil.replaceSchema(url, model.getDbSchema());
            }
            return JdbcUtil.testConn("oracle.jdbc.OracleDriver", model.getUserName(), model.getPassword(), url);
        }
        return false;
    }

    @Override
    public String getTablesSQL(String dbName, String schema) {
        return "SELECT  a.TABLE_NAME,b.COMMENTS FROM user_tables a, user_tab_comments b WHERE a.TABLE_NAME = b.TABLE_NAME";
    }

    @Override
    public List<Object> getValuesSQL(List<Object> paramList, String dataType, String newId) {
        if (dataType.equalsIgnoreCase("DATE")) {
            paramList.add(DateUtil.stringToDate(newId));
        } else if (dataType.equalsIgnoreCase("CLOB") || dataType.equalsIgnoreCase("BLOB")) {
            paramList.add("TO_CHAR('" + newId + "')");
        } else if (dataType.equalsIgnoreCase("NUMBER")) {
            try {
                paramList.add(newId != null ? Integer.valueOf(newId) : null);
            } catch (Exception e) {
                paramList.add(newId != null ? Double.valueOf(newId) : null);
            }
        } else {
            paramList.add(newId);
        }
        return paramList;
    }

    @Override
    public String getSelectColumnSQL(String name, String catalog, String schema) {
        return "SELECT A.COLUMN_NAME,A.F_DATATYPE AS DATA_TYPE FROM \n" +
                "(\n" +
                "SELECT DISTINCT\n" +
                "\tA.COLUMN_ID,\n" +
                "\tA.column_name AS COLUMN_NAME,\n" +
                "\tA.data_type AS F_DATATYPE,\n" +
                "\tA.DATA_LENGTH AS CHARACTER_MAXIMUM_LENGTH,\n" +
                "\tA.DATA_PRECISION AS NUMERIC_PRECISION,\n" +
                "\tA.DATA_SCALE AS NUMERIC_SCALE,\n" +
                "CASE\n" +
                "\t\tA.nullable \n" +
                "\t\tWHEN 'N' THEN\n" +
                "\t\t'0' ELSE '1' \n" +
                "\tEND AS F_ALLOW_NULL,\n" +
                "CASE\n" +
                "\tA.nullable \n" +
                "\tWHEN 'N' THEN\n" +
                "\t'1' ELSE '0' \n" +
                "\tEND AS OLD_PRIMARY,\n" +
                "\tB.comments AS F_FIELD_COMMENT\n" +
                "FROM\n" +
                "\tuser_tab_columns A,\n" +
                "\tuser_col_comments B,\n" +
                "\tall_cons_columns C,\n" +
                "\tUSER_TAB_COMMENTS D \n" +
                "WHERE\n" +
                "\ta.COLUMN_NAME = b.column_name \n" +
                "\tAND A.Table_Name = B.Table_Name \n" +
                "\tAND A.Table_Name = D.Table_Name \n" +
                "\tAND ( A.TABLE_NAME = c.table_name ) \n" +
                "\tAND A.Table_Name = '" + name + "'\n" +
                "ORDER BY A.COLUMN_ID ASC\n" +
                ") A\n" +
                "LEFT JOIN\n" +
                "(\n" +
                "SELECT \n" +
                "\ta.column_name name,\n" +
                "\tCASE WHEN a.column_name=t.column_name THEN 1 ELSE 0 END F_PRIMARY_KEY\n" +
                "FROM \n" +
                "\tuser_tab_columns a\n" +
                "LEFT JOIN (SELECT b.table_name,b.column_name FROM user_cons_columns b\n" +
                "JOIN \n" +
                "\tuser_constraints c \n" +
                "ON c.CONSTRAINT_NAME = b.CONSTRAINT_NAME\n" +
                "WHERE \n" +
                "\tc.constraint_type   ='P') t ON a.table_name=t.table_name\n" +
                "WHERE \n" +
                "\ta.table_name= '" + name + "'\n" +
                ") B \n" +
                "ON \n" +
                "A.COLUMN_NAME = B.NAME";
    }
}

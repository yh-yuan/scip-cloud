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
 * @date ：2022/4/8 16:39
 */
public class SqlServerTestConnectionStrategies implements TestConnectionFactory {

    public final static String DBTYPE = "sqlserver";

    @Override
    public boolean testConnection(TenantLinkModel model) {
        String url = "";
        if (model != null) {
            if (StringUtils.isNotEmpty(model.getConnectionStr())) {
                url = model.getConnectionStr();
            } else {
                url = "jdbc:sqlserver://{host}:{port};databaseName={dbname}";
                url = ParamReplaceUtil.replaceHost(url, model.getHost());
                url = ParamReplaceUtil.replacePort(url, model.getPort());
                url = ParamReplaceUtil.replaceDbname(url, model.getServiceName());
            }
            return JdbcUtil.testConn("com.microsoft.sqlserver.jdbc.SQLServerDriver", model.getUserName(), model.getPassword(), url);
        }
        return false;
    }

    @Override
    public String getTablesSQL(String dbName, String schema) {
        return "SET NOCOUNT ON DECLARE\n" +
                "@TABLEINFO TABLE (\n" +
                "\tNAME VARCHAR ( 50 ),\n" +
                "\tSUMROWS VARCHAR ( 11 ),\n" +
                "\tRESERVED VARCHAR ( 50 ),\n" +
                "\tDATA VARCHAR ( 50 ),\n" +
                "\tINDEX_SIZE VARCHAR ( 50 ),\n" +
                "\tUNUSED VARCHAR ( 50 ),\n" +
                "\tPK VARCHAR ( 50 ) \n" +
                ") DECLARE\n" +
                "@TABLENAME TABLE ( NAME VARCHAR ( 50 ) ) DECLARE\n" +
                "@NAME VARCHAR ( 50 ) DECLARE\n" +
                "@PK VARCHAR ( 50 ) INSERT INTO @TABLENAME ( NAME ) SELECT\n" +
                "O.NAME \n" +
                "FROM\n" +
                "\tSYSOBJECTS O,\n" +
                "\tSYSINDEXES I \n" +
                "WHERE\n" +
                "\tO.ID = I.ID \n" +
                "\tAND O.XTYPE = 'U' \n" +
                "\tAND I.INDID < 2 \n" +
                "ORDER BY\n" +
                "\tI.ROWS DESC,\n" +
                "\tO.NAME\n" +
                "WHILE\n" +
                "\t\tEXISTS ( SELECT 1 FROM @TABLENAME ) BEGIN\n" +
                "\t\tSELECT TOP\n" +
                "\t\t\t1 @NAME = NAME \n" +
                "\t\tFROM\n" +
                "\t\t\t@TABLENAME DELETE @TABLENAME \n" +
                "\t\tWHERE\n" +
                "\t\t\tNAME = @NAME DECLARE\n" +
                "\t\t\t@OBJECTID INT \n" +
                "\t\t\tSET @OBJECTID = OBJECT_ID( @NAME ) SELECT\n" +
                "\t\t\t@PK = COL_NAME( @OBJECTID, COLID ) \n" +
                "\t\tFROM\n" +
                "\t\t\tSYSOBJECTS AS O\n" +
                "\t\t\tINNER JOIN SYSINDEXES AS I ON I.NAME = O.NAME\n" +
                "\t\t\tINNER JOIN SYSINDEXKEYS AS K ON K.INDID = I.INDID \n" +
                "\t\tWHERE\n" +
                "\t\t\tO.XTYPE = 'PK' \n" +
                "\t\t\tAND PARENT_OBJ = @OBJECTID \n" +
                "\t\t\tAND K.ID = @OBJECTID INSERT INTO @TABLEINFO ( NAME, SUMROWS, RESERVED, DATA, INDEX_SIZE, UNUSED ) EXEC SYS.SP_SPACEUSED @NAME UPDATE @TABLEINFO \n" +
                "\t\t\tSET PK = @PK \n" +
                "\t\tWHERE\n" +
                "\t\t\tNAME = @NAME \n" +
                "\tEND SELECT CAST\n" +
                "\t\t( F.NAME AS VARCHAR ( 50 ) ) TABLE_NAME,\n" +
                "\t\tCAST ( ISNULL( P.TDESCRIPTION, F.NAME ) AS VARCHAR ( 50 ) ) F_TABLE_COMMENT\n" +
                "\tFROM\n" +
                "\t\t@TABLEINFO F\n" +
                "\t\tLEFT JOIN (\n" +
                "\t\tSELECT\n" +
                "\t\t\tNAME =\n" +
                "\t\tCASE\n" +
                "\t\t\t\t\n" +
                "\t\t\t\tWHEN A.COLORDER = 1 THEN\n" +
                "\t\t\t\tD.NAME ELSE '' \n" +
                "\t\t\tEND,\n" +
                "\t\t\tTDESCRIPTION =\n" +
                "\t\tCASE\n" +
                "\t\t\t\t\n" +
                "\t\t\t\tWHEN A.COLORDER = 1 THEN\n" +
                "\t\t\t\tISNULL( F.VALUE, '' ) ELSE '' \n" +
                "\t\t\tEND \n" +
                "\t\t\tFROM\n" +
                "\t\t\t\tSYSCOLUMNS A\n" +
                "\t\t\t\tLEFT JOIN SYSTYPES B ON A.XUSERTYPE = B.XUSERTYPE\n" +
                "\t\t\t\tINNER JOIN SYSOBJECTS D ON A.ID = D.ID \n" +
                "\t\t\t\tAND D.XTYPE = 'U' \n" +
                "\t\t\t\tAND D.NAME <> 'DTPROPERTIES'\n" +
                "\t\t\t\tLEFT JOIN SYS.EXTENDED_PROPERTIES F ON D.ID = F.MAJOR_ID \n" +
                "\t\t\tWHERE\n" +
                "\t\t\t\tA.COLORDER = 1 \n" +
                "\t\t\t\tAND F.MINOR_ID = 0 \n" +
                "\t\t\t) P ON F.NAME = P.NAME \n" +
                "\t\tWHERE\n" +
                "\t\t\t1 = 1 \n" +
                "\tORDER BY\n" +
                "\tTABLE_NAME";
    }

    @Override
    public String getSelectColumnSQL(String name, String catalog, String schema) {
        return "SELECT cast(a.name as varchar(50)) COLUMN_NAME , cast(b.name as varchar(50)) DATA_TYPE \n" +
                "FROM syscolumns a left join systypes b on a.xusertype=b.xusertype inner join sysobjects d on a.id=d.id and d.xtype='U' and d.name<>'dtproperties' left join syscomments e on a.cdefault=e.id left join sys.extended_properties g on a.id=g.major_id and a.colid=g.minor_id left join sys.extended_properties f on d.id=f.major_id and f.minor_id=0 where d.name = '" + name + "'\n" +
                "order by a.id,a.colorder";
    }
}

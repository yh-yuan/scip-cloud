package scip.util;

import scip.database.source.DbBase;
import scip.util.factory.TestConnectionFactory;
import scip.util.factory.strategy.*;

public class GetDbStrategies {

    public static TestConnectionFactory getDbStrategies(String dbType) {
        if (dbType.equals(DbBase.MYSQL)) {
            return new MysqlTestConnectionStrategies();
        } else if (dbType.equals(DbBase.SQL_SERVER)) {
            return new SqlServerTestConnectionStrategies();
        } else if (dbType.equals(DbBase.ORACLE)) {
            return new OracleTestConnectionStrategies();
        } else if (dbType.equals(DbBase.KINGBASE_ES)) {
            return new KingbaseTestConnectionStrategies();
        } else if (dbType.equals(DbBase.POSTGRE_SQL)) {
            return new PostgreTestConnectionStrategies();
        } else if (dbType.equals(DbBase.DM)) {
            return new DMTestConnectionStrategies();
        }
        return null;
    }

}

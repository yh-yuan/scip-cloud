package scip.util;

import scip.database.source.DbBase;
import scip.database.util.ConnUtil;
import scip.database.util.DataSourceUtil;
import scip.database.util.DbTypeUtil;
import scip.util.GetDbStrategies;
import scip.util.model.RuleModelList;
import lombok.Cleanup;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.sql.*;
import java.util.*;
import java.util.Date;

@Slf4j
public class CreateDataUtil {

    /**
     * 创建数据库
     *
     * @param dbValue  配置内容
     * @param initData 初始库
     * @param dbName   创建库名
     * @return
     */
    public static boolean createData(DataSourceUtil dbValue, String initData, String dbName, String filePath, SsoUtil ssoUtil,String tenantId) {
        boolean flag = false;
        Connection conn = null;
        try {
            DbBase db = DbTypeUtil.getDb(dbValue);
            conn = JdbcUtil.getConn(db.getDriver(), dbValue.getUserName(), dbValue.getPassword(),
                    db.getDefaultPrepareUrl().replace("{host}", dbValue.getHost())
                            .replace("{port}", String.valueOf(dbValue.getPort())).replace("{dbname}", initData)
                            .replace("{schema}", StringUtil.isNotEmpty(dbValue.getDbSchema()) ? dbValue.getDbSchema() :""));
            // 得到创库SQL
            String sql = createDataSql(dbValue.getDbType(), dbName, dbValue.getPassword());
            String[] split0 = sql.split(";");
            for (String sqlPart : split0) {
                JdbcUtil.custom(conn, sqlPart);
            }
            // postgre情况下
            if (!dbValue.getDbType().equals("PostgreSQL") && !dbValue.getDbType().equals(DbBase.DM) && !dbValue.getDbType().equals("Oracle")) {
                conn = JdbcUtil.getConn(db.getDriver(), dbValue.getUserName(), dbValue.getPassword(),
                        db.getDefaultPrepareUrl().replace("{host}", dbValue.getHost())
                                .replace("{port}", String.valueOf(dbValue.getPort())).replace("{dbname}", dbName)
                                .replace("{schema}", StringUtil.isNotEmpty(dbValue.getDbSchema()) ? dbValue.getDbSchema() :""));
            }
            // 如果是postgre参数取值不同
            if (dbValue.getDbType().equals("PostgreSQL")) {
                String fileSql = readFile(dbValue, dbName, filePath);
                JdbcUtil.custom(conn, fileSql);
            } else if (dbValue.getDbType().equals("Oracle")) {
                String fileSql = readFile(dbValue, dbName, filePath);
                String[] split1 = fileSql.split(";");
                for (String sqlPart : split1) {
                    JdbcUtil.custom(conn, sqlPart);
                }
            } else {
                String fileSql = readFile(dbValue, initData, filePath);
                JdbcUtil.custom(conn, fileSql);
            }
            if(ssoUtil.isEnabled() && StringUtil.isNotEmpty(tenantId)){
                boolean maxKeyFlag = ssoUtil.createdMaxkey(tenantId);
                if(!maxKeyFlag){
                    throw new RuntimeException("同步maxkey租户信息错误");
                }
            }
            flag = true;
        } catch (Exception e) {
            try {
                // 得到删库语句
                JdbcUtil.custom(conn, dropDataSQL(dbValue.getDbType(), dbName));
            } catch (Exception e1) {
            }
            log.error("初始化数据库异常：" + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (Exception e) {
                }
            }
        }
        return flag;
    }

    /**
     * 得到删库语句
     *
     * @param dbType
     * @param dbName
     * @return
     */
    private static String dropDataSQL(String dbType, String dbName) {
        String sql = "";
        if (dbType.equalsIgnoreCase("mysql")) {
            sql = "DROP DATABASE " + dbName;
        } else if (dbType.equalsIgnoreCase("sqlserver")) {
            sql = "DROP DATABASE " + dbName;
        } else if (dbType.equalsIgnoreCase("oracle")) {
            sql = "DROP USER " + dbName;
        } else if (dbType.equalsIgnoreCase(DbBase.DM)) {
            sql = "DROP SCHEMA " + dbName + " RESTRICT";
        } else if (dbType.equalsIgnoreCase("kingbase8")) {
            sql = "DROP DATABASE " + dbName;
        } else if (dbType.equalsIgnoreCase("postgresql")) {
            sql = "DROP SCHEMA " + dbName;
        }
        return sql;
    }

    /**
     * 得到创库语句
     * @param dbType
     * @param dbName
     * @return
     */
    private static String createDataSql(String dbType, String dbName, String password) {
        String sql = "";
        if (dbType.equalsIgnoreCase("mysql")) {
            sql = "CREATE DATABASE " + dbName;
        } else if (dbType.equalsIgnoreCase("sqlserver")) {
            sql = "CREATE DATABASE " + dbName;
        } else if (dbType.equalsIgnoreCase("oracle")) {
            sql = "CREATE USER " + dbName + " IDENTIFIED BY scip_tenant_123456 default tablespace scip_TAB_SPACE;grant connect,resource to " + dbName;
        } else if (dbType.equalsIgnoreCase(DbBase.DM)) {
            sql = "CREATE SCHEMA " + dbName;
        } else if (dbType.equalsIgnoreCase("kingbase")) {
            sql = "CREATE DATABASE WITH OWNER = " + dbName;
        } else if (dbType.equalsIgnoreCase("postgresql")) {
            sql = "CREATE SCHEMA " + dbName;
        }
        return sql;
    }

    /**
     * @param dbValue 配置内容
     * @param dbName  创建库名
     * @return
     */
    private static String readFile(DataSourceUtil dbValue, String dbName, String filePath) {
        String fileName = "";
        if ("MySQL".equalsIgnoreCase(dbValue.getDbType())) {
            fileName = "scip-MySQL.sql";
        } else if ("SQLServer".equalsIgnoreCase(dbValue.getDbType())) {
            fileName = "scip-SQLServer.sql";
        } else if ("Oracle".equalsIgnoreCase(dbValue.getDbType())) {
            fileName = "scip-Oracle.sql";
        } else if ("KingbaseES".equalsIgnoreCase(dbValue.getDbType())) {
            fileName = "scip-KingBase.sql";
        } else if (DbBase.DM.equalsIgnoreCase(dbValue.getDbType())) {
            fileName = "scip-DM.sql";
        } else if ("PostgreSQL".equalsIgnoreCase(dbValue.getDbType())) {
            fileName = "scip-Postgre.sql";
        }
        File file = new File(filePath + fileName);
        String result = "";
        if (file.isFile()) {
            result = getFile(file);
        }
        result = result.replace("${dbName}", dbName);
        //        // 如果是postgre的情况下需要判断是否需要处理初始模式参数，如需处理则将"public"替换成{schema}
//        if (dbValue.getDriverClassName().contains("postgresql")) {
//            String dbSchema = StringUtils.isNotEmpty(dbValue.getSchema()) ? dbValue.getSchema() : "\"public\"";
//            result = result.replaceAll("\\{schema}", dbSchema);
//        }
        // 参数替换
        if (dbValue.getDbType().equals("Oracle")) {
            result = result.replaceAll("\\{schema}", dbName);
            result = result.replaceAll("\\{suffix}", RandomUtil.uuId());
            result = result.replaceAll("\\{initSchema}", dbValue.getUserName());
        }
        return result;
    }

    /**
     * 读取文件的内容
     *
     * @param file 想要读取的文件对象
     * @return 返回文件内容
     */
    private static String getFile(File file) {
        StringBuilder result = new StringBuilder();
        try {
            BufferedReader br = new BufferedReader(new FileReader(file));
            String s = null;
            while ((s = br.readLine()) != null) {
                result.append(System.lineSeparator() + s);
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result.toString();
    }

    /**
     * 随机生成包含大小写字母及数字的字符串
     *
     * @param length 长度
     * @return 字母数字随机数
     */
    public static String getStringRandom(int length) {
        String val = "";
        Random random = new Random();
        //参数length，表示生成几位随机数
        for (int i = 0; i < length; i++) {
            String charOrNum = random.nextInt(2) % 2 == 0 ? "char" : "num";
            //输出字母还是数字
            if ("char".equalsIgnoreCase(charOrNum)) {
                //输出是大写字母还是小写字母
                int temp = random.nextInt(2) % 2 == 0 ? 65 : 97;
                val += (char) (random.nextInt(26) + temp);
            } else if ("num".equalsIgnoreCase(charOrNum)) {
                val += String.valueOf(random.nextInt(10));
            }
        }
        return val;
    }

    /**
     * 删除库
     *
     * @param dbValue 数据源配置
     * @param dbName  数据库名称
     */
    public static void deleteDatabase(DataSourceUtil dbValue, String dbName) {
        try {
            @Cleanup Connection conn = ConnUtil.getConn(dbValue, dbName);
            JdbcUtil.custom(conn, dropDataSQL(dbValue.getDbType(), dbName));
        } catch (Exception e) {
            log.error("删除数据库异常：" + e.getMessage());
        }
    }

    /**
     * 创建数据库
     *
     * @param dbValue  配置内容
     * @param initData 初始库
     * @param dbName   创建库名
     * @return
     */
    public static boolean createColumnData(DataSourceUtil dbValue, String initData, String dbName, SsoUtil ssoUtil,String tenantId) {
        boolean flag = false;
        Connection conn = null;
        // 用来存放所有的参数
        Map<String, String> map = new HashMap<>(16);
        // 所有的表明
        List<Map<String, Object>> tableNames = new ArrayList<>(16);
        Map<String, PreparedStatement> statements = new HashMap<>();
        try {
            DbBase db = DbTypeUtil.getDb(dbValue);
            if ("Oracle".equals(dbValue.getDbType())) {
                conn = JdbcUtil.getConn(db.getDriver(), initData, dbValue.getPassword(),
                        db.getDefaultPrepareUrl().replace("{host}", dbValue.getHost())
                                .replace("{port}", String.valueOf(dbValue.getPort())).replace("{dbname}", initData)
                                .replace("{schema}", StringUtil.isNotEmpty(dbValue.getDbSchema()) ? dbValue.getDbSchema() :""));
            } else {
                conn = JdbcUtil.getConn(db.getDriver(), dbValue.getUserName(), dbValue.getPassword(),
                        db.getDefaultPrepareUrl().replace("{host}", dbValue.getHost())
                                .replace("{port}", String.valueOf(dbValue.getPort())).replace("{dbname}", initData)
                                .replace("{schema}", StringUtil.isNotEmpty(dbValue.getDbSchema()) ? dbValue.getDbSchema() :""));
            }
            /** 1.得到获取表的SQL语句 */
            String dbType = dbValue.getDbType();
            // 初始库名
            String catalog = conn.getCatalog();
            String getTablesSQL = GetDbStrategies.getDbStrategies(dbType).getTablesSQL(catalog, dbValue.getDbSchema());
            /** 2.得到所有表 */
            tableNames = JdbcUtil.queryByList(conn, getTablesSQL, new ArrayList<>());
            conn.setAutoCommit(false);
            PreparedStatement statement = null;
            /* Disgusting one */
            for (Map<String, Object> tableName : tableNames) {
                log.info("正在执行添加语句，表名：" + tableName);
                /** 3.得到表的所有信息 */
                String name = tableName.get("TABLE_NAME") == null ? null : tableName.get("TABLE_NAME").toString();
                if (!StringUtils.isNotEmpty(name)) {
                    name = tableName.get("table_name") == null ? null : tableName.get("table_name").toString();
                }
                if (StringUtils.isNotEmpty(name)) {
                    /** 4.得到所有的字段类型 */
                    String selectColumn = GetDbStrategies.getDbStrategies(dbType).getSelectColumnSQL(name, catalog, dbValue.getDbSchema());
                    List<Map<String, Object>> infoList = JdbcUtil.queryByList(conn, selectColumn, new ArrayList<>());

                    // 生成插入语句
                    String insertSQL = "INSERT INTO " + name + "({columnInfo}) VALUES({paramSize})";
                    int size = infoList.size();
                    StringJoiner placeholder = new StringJoiner(",");
                    // 字段存储起来
                    StringJoiner columnPlaceholder = new StringJoiner(",");
                    while (size > 0) {
                        placeholder.add("?");
                        size--;
                    }
                    insertSQL = insertSQL.replaceAll("\\{paramSize}", placeholder.toString());

                    // 得到查询where条件
                    String whereSQL = GetDbStrategies.getDbStrategies(dbType).getWhereSQL();
                    // 得到了所有的数据
                    List<Map<String, Object>> data = JdbcUtil.queryByList(conn, "select * from " + name + whereSQL, new ArrayList<>());
                    /** 4.开始处理表信息 */
                    // 得到主键列明
                    @Cleanup ResultSet resultSet = null;
                    if (dbValue.getDbType().equals("Oracle")) {
                        resultSet = conn.getMetaData().getPrimaryKeys(null, null, name);
                    } else {
                        resultSet = conn.getMetaData().getPrimaryKeys(catalog, dbValue.getDbSchema(), name);
                    }
                    List<Map<String, Object>> primaryKeyData = JdbcUtil.resultSetByList(resultSet);
                    // 存储表主键
                    List<String> primaryNameList = new ArrayList<>(primaryKeyData.size());
                    if (primaryKeyData.size() > 0) {
                        primaryKeyData.forEach(t -> {
                            if (t.get("COLUMN_NAME") != null) {
                                primaryNameList.add(t.get("COLUMN_NAME").toString());
                            }
                            if (t.get("column_name") != null) {
                                primaryNameList.add(t.get("column_name").toString());
                            }
                        });
                    }

                    // 处理具体列数据
                    for (int i = 0; i < data.size(); i++) {
                        /** 4.1 定义一个参数级用来存储参数 */
                        List<Object> paramList = new ArrayList<>(16);
                        // 得到一行
                        for (String field : data.get(i).keySet()) {
                            // 用旧id赋值
                            String newId = data.get(i).get(field) != null ? data.get(i).get(field).toString() : null;
                            // 记录所有表的主键值放到Map对象中
                            for (String primaryName : primaryNameList) {
                                // 循环数据的时候判断当前key是否和主键key相同，相同则将值存储到map中
                                if (StringUtils.isNotEmpty(field) && field.equals(primaryName)) {
                                    // 是主键的情况用新id替换
                                    newId = RandomUtil.uuId();
                                    if (!map.containsKey(data.get(i).get(field).toString())) {
                                        map.put(data.get(i).get(field).toString(), newId);
                                    } else {
                                        System.out.println("id重复，表明：" + name + "，值为：" + data.get(i).get(field).toString());
                                    }
                                }
                            }
                            // 存储字段名称
                            columnPlaceholder.add(field);

                            // 得到SQL类型
                            String dataType = "";
                            for (Map<String, Object> map1 : infoList) {
                                if (map1.get("COLUMN_NAME") != null && field.equalsIgnoreCase(map1.get("COLUMN_NAME").toString())) {
                                    dataType = map1.get("DATA_TYPE") != null ? map1.get("DATA_TYPE").toString() : "";
                                }
                                if (map1.get("column_name") != null && field.equalsIgnoreCase(map1.get("column_name").toString())) {
                                    dataType = map1.get("data_type") != null ? map1.get("data_type").toString() : "";
                                }
                            }

                            /** 4.2参数的值存到数组中  */
                            // 将租户库id改为需要的
                            if (field.equalsIgnoreCase("F_TenantId")) {
                                paramList.add(dbName);
                            } else {
                                paramList = GetDbStrategies.getDbStrategies(dbType).getValuesSQL(paramList, dataType, newId);
                            }
                        }
                        // 执行插入语句
                        insertSQL = insertSQL.replaceAll("\\{columnInfo}", columnPlaceholder.toString());
                        addBtach(conn, statements, insertSQL, paramList);
                    }
                }
                //插入语句都一样 提前执行
                executeBatchStatements(statements);
            }


            /** 开始替换其他列值完全等于id的情况 */
            /* Disgusting two */
            for (Map<String, Object> tableName : tableNames) {
                log.info("正在执行修改语句，表名：" + tableName);
                /** 3.得到表的所有信息 */
                String name = tableName.get("TABLE_NAME") == null ? null : tableName.get("TABLE_NAME").toString();
                if (!StringUtils.isNotEmpty(name)) {
                    name = tableName.get("table_name") == null ? null : tableName.get("table_name").toString();
                }
                List<Map<String, Object>> infoList = new ArrayList<>(16);
                List<Map<String, Object>> data = new ArrayList<>(16);
                if (StringUtils.isNotEmpty(name)) {
                    /** 4.得到所有的字段类型 */
                    String selectColumn = GetDbStrategies.getDbStrategies(dbType).getSelectColumnSQL(name, catalog, dbValue.getDbSchema());
                    infoList = JdbcUtil.queryByList(conn, selectColumn, new ArrayList<>());

                    // 得到查询where条件
                    String whereSQL = GetDbStrategies.getDbStrategies(dbType).getUpdateWhereSQL(dbName);
                    // 得到了所有的数据
                    data = JdbcUtil.queryByList(conn, "select * from " + name + whereSQL, new ArrayList<>());
                    /** 4.开始处理表信息 */
                    // 处理具体列数据
                    String updateSQL = null;
                    for (int i = 0; i < data.size(); i++) {
                        String id = "";
                        String ids = "";
                        if (data.get(i).get("F_Id") != null) {
                            id = data.get(i).get("F_Id").toString();
                            ids = "F_Id";
                        } else if (data.get(i).get("id") != null){
                            id = data.get(i).get("id").toString();
                            ids = "id";
                        } else if (data.get(i).get("ID") != null){
                            id = data.get(i).get("ID").toString();
                            ids = "ID";
                        } else if (data.get(i).get("f_id") != null){
                            id = data.get(i).get("f_id").toString();
                            ids = "f_id";
                        }
                        // 生成修改语句
                        updateSQL = "UPDATE " + name + " SET {columnInfo} " + GetDbStrategies.getDbStrategies(dbType).getUpdateWhereSQL(dbName);

                        // 字段存储起来
                        StringJoiner columnPlaceholder = new StringJoiner(",");
                        /** 4.1 定义一个参数级用来存储参数 */
                        List<Object> paramList = new ArrayList<>(16);
                        // 得到一行
                        for (String field : data.get(i).keySet()) {
                            // 用旧id赋值
                            String newId = data.get(i).get(field) != null ? data.get(i).get(field).toString() : null;
                            // 验证map中是否有key与值相同的，有则替换成value
                            if (map.containsKey(newId)) {
                                columnPlaceholder.add(field + "=?");

                                // 得到SQL类型
                                String dataType = "";
                                for (Map<String, Object> map1 : infoList) {
                                    if (map1.get("COLUMN_NAME") != null && field.equalsIgnoreCase(map1.get("COLUMN_NAME").toString())) {
                                        dataType = map1.get("DATA_TYPE") != null ? map1.get("DATA_TYPE").toString() : "";
                                    }
                                    if (map1.get("column_name") != null && field.equalsIgnoreCase(map1.get("column_name").toString())) {
                                        dataType = map1.get("data_type") != null ? map1.get("data_type").toString() : "";
                                    }
                                }
                                paramList = GetDbStrategies.getDbStrategies(dbType).getValuesSQL(paramList, dataType, map.get(newId));
                            }
                        }
                        // 执行修改语句
                        if (columnPlaceholder.length() > 0) {
                            updateSQL = updateSQL.replaceAll("\\{columnInfo}", columnPlaceholder.toString());
                            addBtach(conn, statements, updateSQL + " AND " + ids + " = '" + id + "';", paramList);
                        }
                    }
                    executeBatchStatements(statements);


                    /** 处理特殊字段 */
                    /* Disgusting three */
                    List<RuleModelList> ruleList = ReaderUtil.getRuleList();
                    String finalName = name;
                    RuleModelList ruleModelList = ruleList.stream().filter(ruleModel -> finalName.equalsIgnoreCase(ruleModel.getTableName())).findFirst().orElse(null);
                    if (ruleModelList != null) {

                        // 得到这个字段的值
                        String columnName = ruleModelList.getColumnName() != null ? ruleModelList.getColumnName() : "";
                        String[] columnNames = columnName.split(",");
                        // 正确的列明，大小写等
                        List<String> newColumnNames = new ArrayList<>(16);
                        for (String column : columnNames) {
                            // 去字段集合中获取到字段的名称
                            for (Map<String, Object> columnData : infoList) {
                                if (String.valueOf(columnData.get("COLUMN_NAME")).equalsIgnoreCase(column)) {
                                    newColumnNames.add(columnData.get("COLUMN_NAME").toString());
                                }
                            }
                        }

                        for (Map<String, Object> infos : data) {
                            String id = "";
                            String ids = "";
                            if (infos.get("F_Id") != null) {
                                id = infos.get("F_Id").toString();
                                ids = "F_Id";
                            } else if (infos.get("id") != null){
                                id = infos.get("id").toString();
                                ids = "id";
                            } else if (infos.get("ID") != null){
                                id = infos.get("ID").toString();
                                ids = "ID";
                            } else if (infos.get("f_id") != null){
                                id = infos.get("f_id").toString();
                                ids = "f_id";
                            }
                            // 生成修改语句
                            updateSQL = "UPDATE " + name + " SET {columnInfo} " + GetDbStrategies.getDbStrategies(dbType).getUpdateWhereSQL(dbName);
                            StringJoiner columnPlaceholder = new StringJoiner(",");
                            List<Object> paramList = new ArrayList<>(16);

                            for (String newColumnName : newColumnNames) {
                                String replace = infos.get(newColumnName) != null ? infos.get(newColumnName).toString() : "";
                                columnPlaceholder.add(newColumnName + "=?");
                                for (String key : map.keySet()) {
                                    replace = replace.replaceAll(key, map.get(key));
                                }
                                paramList.add(replace);
                            }


                            // 执行修改语句
                            if (columnPlaceholder.length() > 0) {
                                updateSQL = updateSQL.replaceAll("\\{columnInfo}", columnPlaceholder.toString());
                                addBtach(conn, statements, updateSQL + " AND " + ids + " = '" + id + "';", paramList);
                            }
                        }
                        executeBatchStatements(statements);
                    }
                }
            }

            conn.commit();


            if(ssoUtil.isEnabled() && StringUtils.isNotEmpty(tenantId)){
                boolean maxKeyFlag = ssoUtil.createdMaxkey(tenantId);
                if(!maxKeyFlag){
                    throw new RuntimeException("同步maxkey租户信息错误");
                }
            }
            flag = true;
        } catch (Exception e) {
            closeBatchStatements(statements);
            try {
                conn.rollback();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
            /*for (Map<String, Object> tableName : tableNames) {
                String name = tableName.get("TABLE_NAME") == null ? null : tableName.get("TABLE_NAME").toString();
                if (!StringUtils.isNotEmpty(name)) {
                    name = tableName.get("table_name") == null ? null : tableName.get("table_name").toString();
                }
                if (StringUtils.isNotEmpty(name)) {
                    try {
                        JdbcUtil.creDe(conn, "DELETE FROM " + name + " WHERE F_TenantId = '" + dbName + "'", new ArrayList<>());
                    } catch (Exception exception) {
                        exception.printStackTrace();
                        log.error(exception.getMessage());
                    }
                }
            }*/
            e.printStackTrace();
            log.error("初始化数据库异常：" + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException throwables) {

                }
            }
        }
        return flag;
    }

    public static void deleteColumnData(DataSourceUtil dbValue, String dbName) {
        boolean flag = false;
        Connection conn = null;
        // 用来存放所有的参数
        Map<String, String> map = new HashMap<>(16);
        // 所有的表明
        List<Map<String, Object>> tableNames = new ArrayList<>(16);
        try {
            DbBase db = DbTypeUtil.getDb(dbValue);
            conn = JdbcUtil.getConn(db.getDriver(), dbValue.getUserName(), dbValue.getPassword(),
                    db.getDefaultPrepareUrl().replace("{host}", dbValue.getHost())
                            .replace("{port}", String.valueOf(dbValue.getPort())).replace("{dbname}", dbName)
                            .replace("{schema}", StringUtil.isNotEmpty(dbValue.getDbSchema()) ? dbValue.getDbSchema() :""));
            /** 1.得到获取表的SQL语句 */
            String dbType = dbValue.getDbType();
            // 初始库名
            String catalog = conn.getCatalog();
            String getTablesSQL = GetDbStrategies.getDbStrategies(dbType).getTablesSQL(catalog, dbValue.getDbSchema());
            /** 2.得到所有表 */
            tableNames = JdbcUtil.queryByList(conn, getTablesSQL, new ArrayList<>());
            /* Disgusting one */
            for (Map<String, Object> tableName : tableNames) {
                String name = tableName.get("TABLE_NAME") == null ? null : tableName.get("TABLE_NAME").toString();
                if (!StringUtils.isNotEmpty(name)) {
                    name = tableName.get("table_name") == null ? null : tableName.get("table_name").toString();
                }
                if (StringUtils.isNotEmpty(name)) {
                    JdbcUtil.creDe(conn, "DELETE FROM " + name + " WHERE F_TenantId = '" + dbName + "'", new ArrayList<>());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("删除租户报错：" + e.getMessage());
        }
    }

    public static void executeBatchStatements(Map<String, PreparedStatement> statements){
        statements.forEach((k,v)->{
            try {
                v.executeBatch();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }finally {
                try {
                    v.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        statements.clear();
    }
    public static void closeBatchStatements(Map<String, PreparedStatement> statements){
        statements.forEach((k,v)->{
            try {
                v.close();
            } catch (SQLException ee) {
            }
        });
        statements.clear();
    }

    public static void addBtach(Connection conn, Map<String, PreparedStatement> statements, String sql, List<Object> paramList) throws SQLException {
        if(paramList.isEmpty()) return;
        PreparedStatement statement = statements.get(sql);
        if(statement == null) {
            statement = conn.prepareStatement(sql);
            statements.put(sql, statement);
        }
        if(paramList != null){
            for (int ii = 0; ii < paramList.size(); ii++) {
                if (paramList.get(ii) instanceof Date) {
                    statement.setObject(ii + 1, new Timestamp(((Date) paramList.get(ii)).getTime()));
                } else {
                    statement.setObject(ii + 1, paramList.get(ii));
                }
            }
        }
        statement.addBatch();
    }

}

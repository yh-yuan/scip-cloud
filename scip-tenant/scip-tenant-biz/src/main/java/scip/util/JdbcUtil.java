package scip.util;

import lombok.Cleanup;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 *
 * @author scip
 * @version V3.1.0
 * @copyright scip
 * @date 2021/3/16 8:49
 */
@Slf4j
public class JdbcUtil {

    /**
     * 自定义sql语句(适合增、删、改)
     */
    public static int custom(Connection conn, String sql) throws Exception {
        int result = 0;
        try {
            //开启事务
            conn.setAutoCommit(false);
            @Cleanup PreparedStatement preparedStatement = conn.prepareStatement(sql);
            result = preparedStatement.executeUpdate();
            //提交事务
            conn.commit();
            return result;
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new Exception("数据错误:" + e.getMessage());
        }
    }

    /**
     * 自定义sql语句(适合增、删、改)
     */
    public static boolean creDe(Connection conn, String sql, List<?> dataList) throws Exception {
        // ''单引号的字符串内容使用占位符，不会因为字符串内存在封号，而导致分割错误
        String[] batchSql = sql.split(";");
        boolean flag = false;
        conn.setAutoCommit(false);
        /*  事务自动提交（默认true，即自动提交事务）
            注意：表引擎不为InnoDB，回滚失败，MySQL中，DDL创建Create、删除Drop和更改Alter表结构等操作回滚无效。*/
        if(batchSql.length > 1){
            for (String sqlOne : batchSql) {
                // 若使用封号多段SQL，无法定位不同SQL对应的参数，固不使用占位符参数
                @Cleanup PreparedStatement statement = conn.prepareStatement(sqlOne);
                flag = statement.execute();
            }
        }else {
            @Cleanup PreparedStatement statement = conn.prepareStatement(sql);
            for (int i = 0; i < dataList.size(); i++) {
                statement.setObject(i + 1, dataList.get(i));
            }
            flag = statement.execute();
        }
        conn.commit();
        return flag;
    }

    /**
     * update更新语句
     */
    public static Integer update(Connection conn, String sql, List<?> dataList) throws SQLException {
        int update = 0;
        // ''单引号的字符串内容使用占位符，不会因为字符串内存在封号，而导致分割错误
//        String[] batchSql = sql.split(";");
        conn.setAutoCommit(false);
        /*  事务自动提交（默认true，即自动提交事务）
            注意：表引擎不为InnoDB，回滚失败，MySQL中，DDL创建Create、删除Drop和更改Alter表结构等操作回滚无效。*/
//        if(batchSql.length > 1){
//            for (String sqlOne : batchSql) {
//                // 若使用封号多段SQL，无法定位不同SQL对应的参数，固不使用占位符参数
//                @Cleanup PreparedStatement statement = conn.prepareStatement(sqlOne);
//                update = statement.executeUpdate();
//            }
//        }else {
        @Cleanup PreparedStatement statement = conn.prepareStatement(sql);
        for (int i = 0; i < dataList.size(); i++) {
            statement.setObject(i + 1, dataList.get(i));
        }
        conn.commit();
        update = statement.executeUpdate();
//        }
        conn.commit();
        return update;
    }

    /**
     * 连接Connection
     *
     * @return
     */
    public static Connection getConn(String driver, String userName, String password, String url) {
        Connection conn = null;
        try {
            Class.forName(driver);
            conn = DriverManager.getConnection(url, userName, password);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return conn;
    }

    /**
     * 测试Connection能否连接
     *
     * @param driver
     * @param userName
     * @param password
     * @param url
     * @return
     */
    public static Boolean testConn(String driver, String userName, String password, String url) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        FutureTask<Boolean> future = new FutureTask<>( () -> {
            Class.forName(driver);
            Connection connection = DriverManager.getConnection(url, userName, password);
            if (connection != null) {
                return true;
            }
            return false;
        });
        executor.execute(future);
        try {
            // 指定时间内不返回结果就会报 TimeoutException
            future.get(3, TimeUnit.SECONDS);
        } catch (TimeoutException ex) {
            ex.printStackTrace();
            log.error("执行时间超时");
            return false;
        } catch (Exception e) {
            log.error("方法执行出错：" + e.getMessage());
            return false;
        } finally {
            executor.shutdown();
        }
        return true;
    }

    /**
     * ResultSet转Map
     *
     * @return 结果集的Map集合
     * @throws SQLException ignore
     */
    public static List<Map<String, Object>> queryByList(Connection conn, String sql, List<Object> prepareDataList) throws Exception {
        List<Map<String, Object>> mapMods = new ArrayList<>();
        @Cleanup PreparedStatement statement = conn.prepareStatement(sql);
        if(!prepareDataList.isEmpty()){
            for (int i = 0 ; i < prepareDataList.size() ; i++) {
                Object dataObject = prepareDataList.get(i);
                statement.setObject(i + 1, dataObject);
            }
        }
        @Cleanup ResultSet rs = statement.executeQuery();
        while (rs.next()) {
            ResultSetMetaData md = rs.getMetaData();
            Map<String, Object> map = new HashMap<>();
            //获取字段集合信息
            int columnCount = md.getColumnCount();
            for (int i = 1; i <= columnCount; i++) {
                String fieldName = md.getColumnName(i);
                map.put(fieldName, rs.getString(i));
            }
            mapMods.add(map);
        }
        return mapMods;
    }

    /**
     * Rs转List<Map>
     * @param rs
     * @return
     * @throws Exception
     */
    public static List<Map<String, Object>> resultSetByList(ResultSet rs) throws Exception {
        List<Map<String, Object>> mapMods = new ArrayList<>();
        while (rs.next()) {
            ResultSetMetaData md = rs.getMetaData();
            Map<String, Object> map = new HashMap<>();
            //获取字段集合信息
            int columnCount = md.getColumnCount();
            for (int i = 1; i <= columnCount; i++) {
                String fieldName = md.getColumnName(i);
                map.put(fieldName, rs.getString(i));
            }
            mapMods.add(map);
        }
        if (rs != null) {
            rs.close();
        }
        return mapMods;
    }

}

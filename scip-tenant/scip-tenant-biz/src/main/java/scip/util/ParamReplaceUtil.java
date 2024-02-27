package scip.util;

import org.apache.commons.lang3.StringUtils;

/**
 * 参数替换工具类
 *
 * @author ：scip
 * @version: V3.1.0
 * @copyright scip
 * @date ：2022/4/8 14:20
 */
public class ParamReplaceUtil {

    /**
     * 替换Host
     *
     * @param url  连接url
     * @param host
     * @return
     */
    public static String replaceHost(String url, String host) {
        if (StringUtils.isNotEmpty(host)) {
            return url.replace("{host}", host);
        }
        return url;
    }

    /**
     * 替换port
     *
     * @param url
     * @param port
     * @return
     */
    public static String replacePort(String url, String port) {
        if (StringUtils.isNotEmpty(port)) {
            return url.replace("{port}", port);
        }
        return url;
    }

    /**
     * 替换dbname
     *
     * @param url
     * @param dbname
     * @return
     */
    public static String replaceDbname(String url, String dbname) {
        if (StringUtils.isNotEmpty(dbname)) {
            return url.replace("{dbname}", dbname);
        }
        return url;
    }

    /**
     * 替换schema
     *
     * @param url
     * @param schema
     * @return
     */
    public static String replaceSchema(String url, String schema) {
        if (StringUtils.isNotEmpty(schema)) {
            return url.replace("{schema}", schema);
        }
        return url;
    }

}

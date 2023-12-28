package scip.database.util;

import lombok.Data;

/**
 * 日志分类
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class LogWriteUtil {

    public static final String NOTWRITE = "/Log/writeLogRequest";

    public static final String NOTWRITETWO = "/SysConfig/getInfo";

    public static final String WRITELOG = "/Logout";

}

package scip.base.model.logmodel;

import scip.base.PaginationTime;
import lombok.Data;

/**
 * 日志分页参数
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PaginationLogModel extends PaginationTime {

    /**
     * 操作用户
     */
    private String userName;
    /**
     * 操作ip
     */
    private String ipaddress;
    /**
     * 操作模块
     */
    private String moduleName;
    /**
     * 操作类型
     */
    private String requestMethod;

}

package scip.base.model.InterfaceOauth;

import scip.base.PaginationTime;
import lombok.Data;

/**
 * 日志列表查询
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PaginationIntrfaceLog extends PaginationTime {
    private String keyword;
}

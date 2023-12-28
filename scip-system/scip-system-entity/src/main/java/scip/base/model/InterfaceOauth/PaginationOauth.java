package scip.base.model.InterfaceOauth;

import scip.base.Pagination;
import lombok.Data;

/**
 * 接口认证查询参数
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PaginationOauth extends Pagination {
    private String keyword;
}

package scip.base.model.systemconfig;

import lombok.Data;
import scip.base.Pagination;

/**
 * 系统查询参数
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PaginationSystem extends Pagination {
    private String keyword;
}

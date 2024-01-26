package scip.permission.model.user;

import lombok.Data;
import scip.base.Pagination;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PaginationUser extends Pagination {

    private String organizeId;

    private String roleId;


}

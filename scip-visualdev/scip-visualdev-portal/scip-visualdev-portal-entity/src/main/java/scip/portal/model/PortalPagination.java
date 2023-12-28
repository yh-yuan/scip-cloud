package scip.portal.model;

import scip.base.Page;
import scip.base.Pagination;
import lombok.Data;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class PortalPagination extends Pagination {
	/**
	 * 分类
	 */
	private String category;
}

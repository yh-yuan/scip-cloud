package scip.message.model.imrecord;

import scip.base.Pagination;
import lombok.Data;

import java.io.Serializable;

/**
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class PaginationImRecordModel extends Pagination implements Serializable {

    private String toUserId;

    private String formUserId;

}

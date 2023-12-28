package scip.permission.model.user;

import scip.base.Page;
import lombok.Data;

import java.io.Serializable;

/**
 * 通过组织id或关键字查询
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class PageUser extends Page implements Serializable {
    private String organizeId;
}

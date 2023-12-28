package scip.permission.model.user;

import scip.base.Pagination;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class UserModel implements Serializable {
    private Pagination pagination;
    private List<String> id;
}

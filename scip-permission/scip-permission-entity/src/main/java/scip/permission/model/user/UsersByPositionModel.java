package scip.permission.model.user;

import scip.base.Page;
import lombok.Data;

/**
 * 获取岗位成员
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class UsersByPositionModel extends Page {
    private String positionId;
}

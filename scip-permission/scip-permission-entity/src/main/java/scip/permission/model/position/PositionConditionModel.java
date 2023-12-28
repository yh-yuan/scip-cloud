package scip.permission.model.position;

import scip.base.Page;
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
public class PositionConditionModel extends Page implements Serializable {

    /**
     * 部门id
     */
    private List<String> departIds;

    /**
     * 岗位id
     */
    private List<String> positionIds;
}

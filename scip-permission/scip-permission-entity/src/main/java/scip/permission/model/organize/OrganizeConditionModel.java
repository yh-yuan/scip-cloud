package scip.permission.model.organize;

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
public class OrganizeConditionModel extends Page implements Serializable {

    private List<String> departIds;

}

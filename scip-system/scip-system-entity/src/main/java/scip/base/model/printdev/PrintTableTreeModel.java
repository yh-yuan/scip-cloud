package scip.base.model.printdev;

import scip.util.treeutil.SumTree;
import lombok.Data;

/**
 * 类功能
 *
 * @author scip YanYu
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PrintTableTreeModel extends SumTree<PrintTableTreeModel> {

    private String fullName;

}

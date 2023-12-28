package scip.permission.model.usergroup;

import scip.util.treeutil.SumTree;
import lombok.Data;

/**
 * 转树模型
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class GroupTreeModel extends SumTree {
    private String fullName;
    private String type;
    private Long num;

    private Integer enabledMark;
    private String icon;
}

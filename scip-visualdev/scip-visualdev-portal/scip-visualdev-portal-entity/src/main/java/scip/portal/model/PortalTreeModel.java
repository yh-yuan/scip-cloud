package scip.portal.model;

import scip.util.treeutil.SumTree;
import lombok.Data;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
public class PortalTreeModel extends SumTree {
    private String fullName;
    private Long num;
    private String enCode;
    private Long creatorTime;
    private String creatorUser;
    private Long lastModifyTime;
    private String lastModifyUser;
    private Integer enabledMark;
    private Long sortCode;
}

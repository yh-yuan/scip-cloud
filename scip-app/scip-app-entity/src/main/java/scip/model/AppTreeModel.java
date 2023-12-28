package scip.model;

import scip.util.treeutil.SumTree;
import lombok.Data;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
public class AppTreeModel extends SumTree {
    private String enCode;
    private Long num;
    private String fullName;
    private String formType;
    private String type;
    private String icon;
    private String category;
    private String iconBackground;
    private String visibleType;
    private String creatorUser;
    private Long creatorTime;
    private Long sortCode;
    private Integer enabledMark;
    private Boolean isData;
}

package scip.portal.model;

import com.alibaba.fastjson.annotation.JSONField;
import scip.util.treeutil.SumTree;
import lombok.Data;


@Data
public class PortalSelectModel extends SumTree {
    private String fullName;
    @JSONField(name="category")
    private String  parentId;
    private Long sortCode;
}

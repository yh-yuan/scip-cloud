package scip.model.document;

import scip.util.treeutil.SumTree;
import lombok.Data;

@Data
public class DocumentFolderTreeModel extends SumTree {
    private String icon;
    private String fullName;
}

package scip.base.model.dictionarytype;

import scip.util.treeutil.SumTree;
import lombok.Data;

@Data
public class DictionaryTypeModel extends SumTree {
    private String id;
    private String parentId;
    private String fullName;
    private Integer isTree;
    private String enCode;
    private long sortCode;
    private String NewFullName;
    private String deleteMark;
}

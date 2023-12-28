package scip.base.model.dictionarydata;

import scip.util.treeutil.SumTree;
import lombok.Data;

@Data
public class DictionaryDataAllModel extends SumTree {
    private String  fullName;
    private String  enCode;
}

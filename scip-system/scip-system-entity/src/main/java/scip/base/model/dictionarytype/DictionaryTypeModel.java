package scip.base.model.dictionarytype;

import scip.base.model.dictionarydata.DictionaryDataInfoVO;
import scip.util.treeutil.SumTree;
import lombok.Data;

import java.util.List;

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
    private List<DictionaryDataInfoVO> dataList;
}

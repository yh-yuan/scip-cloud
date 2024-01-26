package scip.base.model.dictionarytype;

import lombok.Data;

import java.util.List;

@Data
public class DictonaryTypeReturnVO {
    List<DictionaryTypeListVO> list;
    List<String> ids;
    //all字段里面不包括菜单id
    List<String> all;

    List<String> dataIds;
    //all字段里面不包括菜单id
    List<String> dataAll;
}

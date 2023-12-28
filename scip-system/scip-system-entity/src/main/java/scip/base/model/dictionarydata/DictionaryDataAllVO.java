package scip.base.model.dictionarydata;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DictionaryDataAllVO {
    private String  id;
    private String  fullName;
    private String parentId;
    //给前端增加的
    private String enCode;
    private List<DictionaryDataAllVO> children;
}

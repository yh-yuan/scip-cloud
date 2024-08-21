package scip.base.model.util;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class DictionaryDataVO implements Serializable {

    private List<String> ids;
}

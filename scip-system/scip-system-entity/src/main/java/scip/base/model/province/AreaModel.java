package scip.base.model.province;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class AreaModel implements Serializable {
    private List<List<String>> idsList;
}

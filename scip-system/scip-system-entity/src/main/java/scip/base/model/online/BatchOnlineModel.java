package scip.base.model.online;

import lombok.Data;

import java.io.Serializable;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class BatchOnlineModel implements Serializable {
    private String[] ids;
}

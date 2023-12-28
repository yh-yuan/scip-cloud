package scip.permission.model;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
@NoArgsConstructor
public class SysThirdDeleteModel {
    private Boolean isBatch;
    private String userId;
    private String accessToken;

    public SysThirdDeleteModel(Boolean isBatch, String userId, String accessToken) {
        this.isBatch = isBatch;
        this.userId = userId;
        this.accessToken = accessToken;
    }
}

package scip.permission.model;

import scip.permission.entity.UserEntity;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
@NoArgsConstructor
public class SynOrganizeDeleteModel {
    private Boolean isBatch;
    private String organizeId;
    private String accessToken;
    public SynOrganizeDeleteModel(Boolean isBatch, String organizeId, String accessToken) {
        this.isBatch = isBatch;
        this.organizeId = organizeId;
        this.accessToken = accessToken;
    }
}

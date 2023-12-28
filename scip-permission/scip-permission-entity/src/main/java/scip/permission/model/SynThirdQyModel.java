package scip.permission.model;

import scip.permission.entity.UserEntity;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 同步到企业微信model
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
@NoArgsConstructor
public class SynThirdQyModel {
    private Boolean isBatch;
    private UserEntity userEntity;
    private String accessToken;

    public SynThirdQyModel(Boolean isBatch, UserEntity userEntity, String accessToken) {
        this.isBatch = isBatch;
        this.userEntity = userEntity;
        this.accessToken = accessToken;
    }
}

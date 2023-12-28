package scip.permission.model;

import scip.permission.entity.OrganizeEntity;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 组织或部门同步到第三方
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
@NoArgsConstructor
public class SynOrganizeModel {
    private Boolean isBatch;
    private OrganizeEntity deptEntity;
    private String accessToken;

    public SynOrganizeModel(Boolean isBatch, OrganizeEntity deptEntity, String accessToken) {
        this.isBatch = isBatch;
        this.deptEntity = deptEntity;
        this.accessToken = accessToken;
    }
}

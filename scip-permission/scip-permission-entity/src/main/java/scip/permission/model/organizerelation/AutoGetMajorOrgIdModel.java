package scip.permission.model.organizerelation;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class AutoGetMajorOrgIdModel implements Serializable {
    private String userId;
    private List<String> orgIds;
    private String organizeId;

    public AutoGetMajorOrgIdModel() {
    }

    public AutoGetMajorOrgIdModel(String userId, List<String> orgIds, String organizeId) {
        this.userId = userId;
        this.orgIds = orgIds;
        this.organizeId = organizeId;
    }
}

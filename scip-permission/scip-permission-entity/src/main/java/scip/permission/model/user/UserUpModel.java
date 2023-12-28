package scip.permission.model.user;

import scip.permission.entity.UserEntity;
import lombok.Data;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class UserUpModel {

    private Integer num;

    private UserEntity entity;

    public UserUpModel() {
    }

    public UserUpModel(Integer num, UserEntity entity) {
        this.num = num;
        this.entity = entity;
    }
}

package scip.permission.model.user;

import scip.base.Pagination;
import lombok.Data;

@Data
public class UserIdModelByPage extends UserIdModel {

    private Pagination pagination;
    
}

package scip.permission.model.user;

import scip.base.Pagination;
import lombok.Data;

import java.io.Serializable;

@Data
public class UserLogForm extends Pagination implements Serializable {
    private String startTime;
    private String endTime;
    private int category;
}

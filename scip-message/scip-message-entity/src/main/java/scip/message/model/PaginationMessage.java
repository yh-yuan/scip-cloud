package scip.message.model;

import scip.base.Pagination;
import lombok.Data;

@Data
public class PaginationMessage extends Pagination {

    private String type;

    private String parentType;

    private String bussinessType;

    private String isRead;

    private String userId;

    /** 父节点id */
    private String dictType;
    /** 发起人员 */
    private String operatorUserId;
    /** 开始日期 */
    private String startTime;
    /** 结束日期 */
    private String endTime;

}

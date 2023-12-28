package scip.engine.model.flowtask.method;

import scip.engine.model.flowengine.shuntjson.nodejson.ChildNodeList;
import lombok.Data;

import java.util.Date;

/**
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class TaskOperatoUser {
    /**
     * 审批人id
     */
    private String handLeId;
    /**
     * 审批日期
     */
    private Date date;
    /**
     * 当前节点数据
     */
    private ChildNodeList childNode;
    /**
     * 经办id
     */
    private String id;
    /**
     * 回流id
     */
    private String  rollbackId;
    /**
     * 是否冻结审批
     */
    private Boolean rejectUser = false;
    /**
     * 自动审批
     */
    private String automation;
    /**
     * 第几条数据
     */
    private long sortCode;
}


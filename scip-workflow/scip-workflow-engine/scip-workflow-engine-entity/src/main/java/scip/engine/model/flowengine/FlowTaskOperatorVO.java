package scip.engine.model.flowengine;

import lombok.Data;

import java.util.Date;

/**
 * 流程经办
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowTaskOperatorVO {

    /**
     * 节点经办主键
     */
    private String id;

    /**
     * 经办对象
     */
    private String handleType;

    /**
     * 节点类型
     */
    private String type;

    /**
     * 经办主键
     */
    private String handleId;

    /**
     * 处理状态 0-拒绝、1-同意
     */
    private Integer handleStatus;

    /**
     * 处理时间
     */
    private Date handleTime;

    /**
     * 节点编码
     */
    private String nodeCode;

    /**
     * 节点名称
     */
    private String nodeName;

    /**
     * 是否完成
     */
    private Integer completion;

    /**
     * 描述
     */
    private String description;

    /**
     * 创建时间
     */
    private Date creatorTime;

    /**
     * 状态 0.新流程 -1.无用数据 1加签人
     */
    private Integer state;

    /**
     * 父节点id
     */
    private String parentId;

    /**
     * 流程编码
     */
    private String flowCode;

    /**
     * 流程标题
     */
    private String flowName;

    /**
     * 任务主键
     */
    private String taskId;

    /**
     * 节点主键
     */
    private String taskNodeId;

    /**
     * 流程主键
     */
    private String flowId;

    private int status;

    private String fullName;

    private int formType;

    /** 流程实例ID 等同taskId */
    private String processId;
    /** 发起人员 */
    private String operatorUser;
    /** 发起时间 */
    private Date operatorTime;
    /** 上一个处理人 */
    private String lastOperatorUser;
    /** 发起人员账号 */
    private String operatorAccount;
    /** 上一个处理人账号 */
    private String lastOperatorAccount;

}

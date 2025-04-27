package scip.engine.entity;

import lombok.Data;

@Data
public class FlowTaskCurrentNode {

    private String flowTaskId;

    private String flowTaskNodeId;

    private String flowTaskOperatorId;

    private String currentNodeName;

    private String handleId;

    //上一审批人
    private String lastHandleId;

    //审批结束时间
    private String endTime;

    private Integer completed = 0;
}

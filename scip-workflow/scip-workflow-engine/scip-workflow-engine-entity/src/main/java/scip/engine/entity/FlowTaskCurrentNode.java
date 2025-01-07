package scip.engine.entity;

import lombok.Data;

@Data
public class FlowTaskCurrentNode {

    private String flowTaskId;

    private String flowTaskNodeId;

    private String flowTaskOperatorId;

    private String currentNodeName;
}

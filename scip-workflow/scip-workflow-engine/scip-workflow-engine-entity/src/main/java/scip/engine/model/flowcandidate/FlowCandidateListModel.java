package scip.engine.model.flowcandidate;

import lombok.Data;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
public class FlowCandidateListModel {
    private String nodeId;
    private String nodeName;
    private Boolean isCandidates = false;
    private Boolean isBranchFlow = false;
    private Boolean hasCandidates = false;
}

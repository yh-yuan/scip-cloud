package scip.engine.model.flowcandidate;

import lombok.Data;

import java.util.List;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
public class FlowCandidateVO {

    private List<FlowCandidateListModel> list;
    /**
     * 1.有分支 //2.没有分支有候选人 //3.没有分支也没有候选人
     */
    private Integer type;
}

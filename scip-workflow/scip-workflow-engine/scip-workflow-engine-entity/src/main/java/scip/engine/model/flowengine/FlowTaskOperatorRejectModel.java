package scip.engine.model.flowengine;

import lombok.Data;

import java.util.Date;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowTaskOperatorRejectModel {
    private String id;
    private Integer state;
    private Integer handleStatus;
    private Date handleTime;
//    private Integer completion;
    private String draftData;
}

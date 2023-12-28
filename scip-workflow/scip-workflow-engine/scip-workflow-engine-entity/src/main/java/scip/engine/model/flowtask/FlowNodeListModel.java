package scip.engine.model.flowtask;

import scip.engine.entity.FlowTaskNodeEntity;
import scip.engine.model.flowengine.FlowModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlowNodeListModel {
    private List<FlowTaskNodeEntity> dataAll = new ArrayList<>();
    private FlowModel flowModel = new FlowModel();
    private Boolean isAdd = false;
    private FlowTaskNodeEntity taskNode = new FlowTaskNodeEntity();
    private Long num = 1L;
}

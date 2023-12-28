package scip.engine.model.flowengine;

import scip.engine.entity.FlowTaskNodeEntity;
import scip.engine.model.flowengine.shuntjson.nodejson.ChildNodeList;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FlowDataModel {
    private ChildNodeList childNodeList;
    private List<FlowTaskNodeEntity> taskNodeList;
    private FlowModel flowModel;
    private Boolean isAssig = true;
    private Boolean isData = true;

}

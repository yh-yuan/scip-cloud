package scip.engine.model.flowmessage;

import scip.engine.entity.FlowTaskOperatorRecordEntity;
import scip.engine.model.flowengine.shuntjson.childnode.TemplateJsonModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowEventModel {

    //数据
    private String dataJson;
    //表单数据
    private Map<String, Object> data;
    //系统匹配
    private TemplateJsonModel templateJson;
    //操作对象
    private FlowTaskOperatorRecordEntity record;

}

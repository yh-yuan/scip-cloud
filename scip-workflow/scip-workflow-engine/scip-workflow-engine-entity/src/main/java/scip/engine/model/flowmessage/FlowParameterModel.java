package scip.engine.model.flowmessage;

import lombok.Data;

import java.util.Map;

/**
 * 事件对象
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowParameterModel {
    private String interId;
    private Map<String, String> parameterMap;
}

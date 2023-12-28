package scip.engine.model.flowengine.shuntjson.childnode;

import lombok.Data;

/**
 * 解析引擎
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
public class TimeOutConfig {
    /**开关**/
    private Boolean on = false;
    /**数量**/
    private Integer quantity;
    /**类型 day、 hour、 minute**/
    private String type;
    /**同意1 拒绝2**/
    private Integer handler;
}

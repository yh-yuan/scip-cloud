package scip.engine.model.flowengine.shuntjson.childnode;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 解析引擎
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
public class MsgConfig {
    /**
     * 0.关闭  1.自定义  2.同步发起配置  3.默认
     */
    private Integer on = 0;
    private String msgId;
    private String interfaceId;
    private String msgName;
    private List<SendConfigTemplateJsonModel> templateJson = new ArrayList<>();
}

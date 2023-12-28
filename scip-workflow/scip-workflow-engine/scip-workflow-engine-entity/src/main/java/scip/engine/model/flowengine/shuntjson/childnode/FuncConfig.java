package scip.engine.model.flowengine.shuntjson.childnode;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FuncConfig {

    private Boolean on = false;
    private String msgId;
    private String interfaceId;
    private String msgName;
    private List<TemplateJsonModel> templateJson = new ArrayList<>();
}

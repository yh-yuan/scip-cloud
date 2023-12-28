package scip.model.form;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@Accessors(chain = true)
public class FlowFieldModel {
    /**
     *__vModel__
     */
    String filedId;
    /**
     *__config__.label
     */
    String filedName;
    /**
     *__config__.scipKey
     */
    String scipKey;
    /**
     *__config__.required
     */
    String required;
}

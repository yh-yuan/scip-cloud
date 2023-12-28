package scip.permission.model.position;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PositionConditionSelectorVO extends PositionSelectorVO implements Serializable {

    @JsonIgnore
    private String organizeIdTree;

}

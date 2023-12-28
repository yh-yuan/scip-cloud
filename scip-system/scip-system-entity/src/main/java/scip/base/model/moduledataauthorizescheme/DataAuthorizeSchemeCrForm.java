package scip.base.model.moduledataauthorizescheme;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class DataAuthorizeSchemeCrForm {
    @NotBlank(message = "方案名称不能为空")
    private String fullName;

    private Object conditionJson;

    private String conditionText;

    private String moduleId;

    @NotBlank(message = "方案编码不能为空")
    private String enCode;

    /**
     * 全部数据标识
     */
    private Integer allData;
}

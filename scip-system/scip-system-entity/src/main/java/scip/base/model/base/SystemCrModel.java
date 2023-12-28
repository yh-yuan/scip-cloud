package scip.base.model.base;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class SystemCrModel implements Serializable {

    @NotBlank(message = "系统名称不能为空")
    private String fullName;

    @NotBlank(message = "系统编码不能为空")
    private String enCode;

    @NotBlank(message = "系统图标不能为空")
    private String icon;

    private Long sortCode;

    private Integer enabledMark;

    private String description;

    private String propertyJson;
}

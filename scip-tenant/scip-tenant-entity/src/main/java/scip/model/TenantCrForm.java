package scip.model;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;


/**
 *
 * BaseTenant模型
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip
 * @日期： 2020-12-17 16:09:07
 */
@Data
public class TenantCrForm implements Serializable {
    @NotBlank(message = "租户号不能为空")
    private String enCode;

    @NotBlank(message = "姓名不能为空")
    private String fullName;

    @NotBlank(message = "公司名称不能为空")
    private String companyName;

    private long expiresTime;

    private String description;

    /**
     * 数据模式
     */
    @NotNull(message = "数据模式不能为空")
    private Integer dataSchema;

    /**
     * 配置连接
     */
    private List<TenantLinkModel> linkList;
}

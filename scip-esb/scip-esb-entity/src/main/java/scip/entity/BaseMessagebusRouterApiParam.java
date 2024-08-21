package scip.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * esb-api
 * 版本： V3.0.0
 * 版权： 上海建科(https://www.scipsoft.com)
 * 作者： scip
 * 日期： 2020-12-31
 *
 * @author ly
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "base_messagebus_router_api_param", autoResultMap = true)
public class BaseMessagebusRouterApiParam implements Serializable {
    @TableField("F_CustomerRouterApiId")
    private String fCustomerRouterApiId;
    @TableField("F_ParamName")
    private String fParamName;
    @TableField("F_ParamOperator")
    private String fParamOperator;
    @TableField("F_ParamValue")
    private String fParamValue;
    @TableField("F_TenantId")
    private String fTenantId;

}

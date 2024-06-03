package scip.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * esb-api 上游服务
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
@TableName(value = "base_messagebus_customer_api", autoResultMap = true)
public class BaseMessagebusCustomerApi implements Serializable {

    @TableId(value = "F_Id", type = IdType.NONE)
    private String fId;

    @TableField("F_Name")
    private String fName;

    @TableField("F_Ip_Port")
    private String fIpPort;

    @TableField("F_Client_Cert")
    private String fClientCert;

    @TableField("F_Client_Key")
    private String fClientKey;

    @TableField("F_Scheme")
    private String fScheme;

    @TableField("F_TenantId")
    private String fTenantId;

    @TableField("F_Jwt_Key")
    private String fJwtKey;

}

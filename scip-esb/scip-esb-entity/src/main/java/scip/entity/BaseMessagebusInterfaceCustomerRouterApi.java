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
@TableName(value = "base_messagebus_interface_customer_route_api", autoResultMap = true)
public class BaseMessagebusInterfaceCustomerRouterApi implements Serializable {

    @TableId(value = "F_Id", type = IdType.NONE)
    private String fId;
    @TableField("F_EnCode")
    private String fEnCode;

    @TableField("F_Name")
    private String fName;

    @TableField("F_Customer_Id")
    private String fCustomerId;

    @TableField("F_Request_Uri")
    private String fRequestUri;

    @TableField("F_Proxy_Rewrite")
    private String fProxyRewrite;

    @TableField("F_Status")
    private Integer fStatus;

    @TableField("F_Config_Json")
    private String fConfigJson;

    @TableField("F_TenantId")
    private String fTenantId;

    @TableField("F_Publish")
    private Integer fPublish;

    @TableField("F_WebSocket")
    private Integer fWebSocket;

    @TableField("F_TimeOut")
    private Integer fTimeOut;

    @TableField("F_ApiSix_Id")
    private String fApiSixId;

    @TableField("F_Request_Template")
    private String fRequestTemplate;

    @TableField("F_Response_Template")
    private String fResponseTemplate;

    @TableField("F_Traffic_Enable")
    private Integer fTrafficEnable;

    @TableField("F_LimitConn")
    private Integer fLimitConn;

    @TableField("F_LimitBurst")
    private Integer fLimitBurst;

    @TableField("F_DefaultConnDelay")
    private Double fDefaultConnDelay;

    @TableField("F_LimitCount")
    private Integer fLimitCount;

    @TableField("F_TimeWindow")
    private Integer fTimeWindow;

    @TableField("F_DefaultParam")
    private String fDefaultParam;

    @TableField("F_ReturnParam")
    private String fReturnParam;

}

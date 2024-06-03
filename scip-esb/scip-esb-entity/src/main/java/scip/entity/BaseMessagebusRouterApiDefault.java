package scip.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * api路由默认属性值
 *
 * @author ly
 * 2024/5/7
 * {"name":"test_001","desc":"","status":1,"methods":["GET","POST","PUT","DELETE","PATCH","HEAD","OPTIONS","CONNECT","TRACE","PURGE"],"priority":0,"labels":{},"uri":"/*","upstream":{"type":"roundrobin","pass_host":"pass","scheme":"http","timeout":{"connect":6,"send":6,"read":6},"keepalive_pool":{"size":320,"idle_timeout":60,"requests":1000},"nodes":{"192.168.126.201:9801":1}}}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "base_messagebus_router_api_default", autoResultMap = true)
public class BaseMessagebusRouterApiDefault implements Serializable {

    @TableField("F_Id")
    private String fId;

    @TableField("F_Priority")
    private Integer fPriority;

    @TableField("F_Upstream_Type")
    private String fUpstreamType;

    @TableField("F_Upstream_Pass_Host")
    private String fUpstreamPassHost;

    @TableField("F_Upstream_Timeout_Connect")
    private int fUpstreamTimeoutConnect;

    @TableField("F_Upstream_Timeout_Send")
    private int fUpstreamTimeoutSend;

    @TableField("F_Upstream_Timeout_Read")
    private int fUpstreamTimeoutRead;

    @TableField("F_Keepalive_Pool_Size")
    private int fKeepalivePoolSize;

    @TableField("F_Keepalive_Pool_Idle_Timeout")
    private int fKeepalivePoolIdleTimeout;

    @TableField("f_Keepalive_Pool_Idle_Requests")
    private int FKeepalivePoolIdleRequests;

    @TableField("F_Methods")
    private String fMethods;

    @TableField("F_TenantId")
    private String fTenantId;

}

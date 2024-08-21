package scip.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * esb-xml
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
@TableName(value = "base_messagebus_router", autoResultMap = true)
public class BaseMessagebusRouter implements Serializable {

    @TableId(value = "F_Id", type = IdType.NONE)
    private String fId;
    @TableField("F_BusId")
    private String fBusId;
    @TableField("F_EnCode")
    private String fEnCode;
    @TableField("F_Name")
    private String fName;
    @TableField("F_Xml")
    private String fXml;
    @TableField("F_TheOrder")
    private Integer fTheOrder;
    @TableField("F_EnabledMark")
    private Integer fEnabledMark;
    @TableField("F_DeleteMark")
    private Integer fDeleteMark;
    @TableField("F_DeleteTime")
    private Date fDeleteTime;
    @TableField("F_DeleteUserId")
    private String fDeleteUserId;
    @TableField("F_CreatorTime")
    private Date fCreatorTime;
    @TableField("F_CreatorUserId")
    private String fCreatorUserId;
    @TableField("F_LastModifyTime")
    private Date fLastModifyTime;
    @TableField("F_LastModifyUserId")
    private String fLastModifyUserId;
    @TableField("F_TenantId")
    private String fTenantId;

}

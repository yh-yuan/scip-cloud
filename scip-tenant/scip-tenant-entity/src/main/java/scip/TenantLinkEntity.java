package scip;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 租户数据连接
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@TableName("base_tenantlink")
public class TenantLinkEntity implements Serializable {

    @TableId("F_ID")
    private String id;

    @TableField("F_FULLNAME")
    private String fullName;

    @TableField("F_CONFIGTYPE")
    private Integer configType;

    @TableField("F_HOST")
    private String host;

    @TableField("F_PORT")
    private Integer port;

    @TableField("F_USERNAME")
    private String userName;

    @TableField("F_PASSWORD")
    private String password;

    @TableField("F_SERVICENAME")
    private String serviceName;

    @TableField("F_DESCRIPTION")
    private String description;

    @TableField("F_SORTCODE")
    private Long sortCode;

    @TableField("F_ENABLEDMARK")
    private String enabledMark;

    @TableField("F_CREATORTIME")
    private Date creatorTime;

    @TableField("F_CREATORUSERID")
    private String creatorUserId;

    @TableField("F_LASTMODIFYTIME")
    private String lastModifyTime;

    @TableField("F_LASTMODIFYUSERID")
    private Date lastModifyUserId;

    @TableField("F_DELETEMARK")
    private String deleteMark;

    @TableField("F_DELETETIME")
    private Date deleteTime;

    @TableField("F_DELETEUSERID")
    private String deleteUserId;

    @TableField("F_DBSCHEMA")
    private String dbSchema;

    @TableField("F_TABLESPACE")
    private String tableSpace;

    @TableField("F_ORACLEPARAM")
    private String oracleParam;

    @TableField("F_CONNECTIONSTR")
    private String connectionStr;

    @TableField("F_TENANTID")
    private String tenantId;

    @TableField("F_DBTYPE")
    private String dbType;

}

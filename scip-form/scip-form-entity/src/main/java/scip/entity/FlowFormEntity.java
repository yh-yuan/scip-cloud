package scip.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@TableName("flow_engineform")
public class FlowFormEntity {

    /**
     * 主键
     */
    @TableId("F_ID")
    private String id;

    /**
     * 表单编码
     */
    @TableField("F_ENCODE")
    private String enCode;

    /**
     * 表单名称
     */
    @TableField("F_FULLNAME")
    private String fullName;

    /**
     * 流程类型：0-发起流程，1-功能流程
     */
    @TableField("F_FLOWTYPE")
    private Integer flowType;
    /**
     * 表单类型：1-系统表单，2-自定义表单
     */
    @TableField("F_FORMTYPE")
    private Integer formType;
    /**
     * 表单分类
     */
    @TableField("F_CATEGORY")
    private String category;
    /**
     * Web地址
     */
    @TableField("F_URLADDRESS")
    private String urlAddress;
    /**
     * APP地址
     */
    @TableField("F_APPURLADDRESS")
    private String appUrlAddress;
    /**
     * 接口路径
     */
    @TableField("F_INTERFACEURL")
    private String interfaceUrl;
    /**
     * 属性字段
     */
    @TableField("F_PROPERTYJSON")
    private String propertyJson;
    /**
     * 描述
     */
    @TableField("F_DESCRIPTION")
    private String description;
    /**
     * 排序码
     */
    @TableField("F_SORTCODE")
    private Long sortCode;
    /**
     * 有效标志：0-草稿1-发布
     */
    @TableField("F_ENABLEDMARK")
    private Integer enabledMark;
    /**
     * 创建时间
     */
    @TableField("F_CREATORTIME")
    private Date creatorTime;
    /**
     * 创建用户
     */
    @TableField("F_CREATORUSERID")
    private String creatorUserId;
    /**
     * 修改时间
     */
    @TableField("F_LASTMODIFYTIME")
    private Date lastModifyTime;
    /**
     * 修改用户
     */
    @TableField("F_LASTMODIFYUSERID")
    private String lastModifyUserId;
    /**
     * 删除标志
     */
    @TableField("F_DELETEMARK")
    private Integer deleteMark;
    /**
     * 删除时间
     */
    @TableField("F_DELETETIME")
    private Date deleteTime;
    /**
     * 删除用户
     */
    @TableField("F_DELETEUSERID")
    private String deleteUserId;
    /**
     * 草稿版本json
     */
    @TableField("F_DRAFTJSON")
    private String draftJson;
    /**
     * 关联数据连接id
     */
    @TableField("F_DBLINKID")
    private String dbLinkId;
    /**
     * 关联的表
     */
    @TableField("F_TABLEJSON")
    private String tableJson;

    /**
     * 关联流程id
     */
    @TableField(value = "F_FLOWID")
    private String flowId;

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

    /**
     * 模板id
     */
    @TableField("F_TEMPLATEID")
    private String templateId;


}


package scip.base.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 打印模板-实体类
 *
 * @author scip YY
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@EqualsAndHashCode
@TableName("base_printdev")
public class PrintDevEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键_id
     */
    @TableId("F_Id")
    private String id;

    /**
     * 名称
     */
    @TableField("F_FullName")
    private String fullName;

    /**
     * 编码
     */
    @TableField("F_Encode")
    private String enCode;

    /**
     * 分类
     */
    @TableField("F_Category")
    private String category;

    /**
     * 类型
     */
    @TableField("F_Type")
    private Integer type;

    /**
     * 描述
     */
    @TableField("F_Description")
    private String description;

    /**
     * 排序码
     */
    @TableField("F_SortCode")
    private Long sortCode;

    /**
     * 有效标志
     */
    @TableField("F_EnabledMark")
    private Integer enabledMark;

    /**
     * 创建时间
     */
    @TableField(value = "F_CreatorTime",fill = FieldFill.INSERT)
    private Date creatorTime;

    /**
     * 创建用户_id
     */
    @TableField(value = "F_CreatorUserId",fill = FieldFill.INSERT)
    private String creatorUserId;

    /**
     * 修改时间
     */
    @TableField(value = "F_LastModifyTime",fill = FieldFill.UPDATE)
    private Date lastModifyTime;

    /**
     * 修改用户_id
     */
    @TableField(value = "F_LastModifyUserId",fill = FieldFill.UPDATE)
    private String lastModifyUserId;

    /**
     * 删除标志
     */
    @TableField("F_DeleteMark")
    private Integer deleteMark;

    /**
     * 删除时间
     */
    @TableField("F_DeleteTime")
    private LocalDateTime deleteTime;

    /**
     * 删除用户_id
     */
    @TableField("F_DeleteUserId")
    private String deleteUserId;

    /**
     * 连接数据 _id
     */
    @TableField("F_DbLinkId")
    private String dbLinkId;

    /**
     * sql语句
     */
    @TableField("F_SqlTemplate")
    private String sqlTemplate;

    /**
     * 左侧字段
     */
    @TableField("F_LeftFields")
    private String leftFields;

    /**
     * 打印模板
     */
    @TableField("F_PrintTemplate")
    private String printTemplate;

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;


}

package scip.base.model.dictionarytype;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import scip.base.entity.DictionaryTypeEntity;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class DictionaryTypeVO extends DictionaryTypeEntity {

    /**
     * 主键
     */
    @TableId("F_ID")
    private String id;

    /**
     * 上级
     */
    @TableField("F_PARENTID")
    private String parentId;

    /**
     * 名称
     */
    @TableField("F_FULLNAME")
    private String fullName;

    /**
     * 编码
     */
    @TableField("F_ENCODE")
    private String enCode;

    /**
     * 树形
     */
    @TableField("F_ISTREE")
    private Integer isTree;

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
     * 有效标志
     */
    @TableField("F_ENABLEDMARK")
    private Integer enabledMark;


    /**
     * 创建时间
     */
    @TableField(value = "F_CREATORTIME",fill = FieldFill.INSERT)
    private Date creatorTime;

    /**
     * 创建用户
     */
    @TableField(value = "F_CREATORUSERID",fill = FieldFill.INSERT)
//    @JSONField(name = "F_CreatorUserId")
    private String creatorUserId;

    /**
     * 修改时间
     */
    @TableField(value = "F_LASTMODIFYTIME",fill = FieldFill.UPDATE)
    private Date lastModifyTime;

    /**
     * 修改用户
     */
    @TableField(value = "F_LASTMODIFYUSERID",fill = FieldFill.UPDATE)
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
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

    /**
     * 模板id
     */
    @TableField("F_TEMPLATEID")
    private String templateId;

    private List<DictionaryTypeVO> children = new ArrayList<>();
//    private String fullName;
//    private String enCode;
//    private long sortCode;
//    private String templateId;
//    private String deleteMark;
//    private Integer isChecked;
    private String itemId;
    private String newFullName;




}

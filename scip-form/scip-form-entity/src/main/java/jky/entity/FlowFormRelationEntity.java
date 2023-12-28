package scip.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 流程表单关联表
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@TableName("flow_engineform_relation")
public class FlowFormRelationEntity {
    /**
     * 主键
     */
    @TableId("F_ID")
    private String id;
    /**
     * 流程版本id
     */
    @TableField("F_FLOWID")
    private String flowId;
    /**
     * 表单id
     */
    @TableField("F_FORMID")
    private String formId;
}

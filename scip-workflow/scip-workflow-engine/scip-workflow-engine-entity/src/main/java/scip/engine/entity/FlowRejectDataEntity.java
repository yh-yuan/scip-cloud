package scip.engine.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 流程依次审批用户
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
@TableName("flow_rejectData")
public class FlowRejectDataEntity {
    /**
     * 主键
     */
    @TableId("F_ID")
    private String id;

    /**
     * 节点数据
     */
    @TableField("F_TASKNODEJSON")
    private String taskNodeJson;

    /**
     * 流程任务
     */
    @TableField("F_TASKJSON")
    private String taskJson;

    /**
     * 经办数据
     */
    @TableField("F_TASKOPERATORJSON")
    public String taskOperatorJson;


}

package scip.permission.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName(value = "sl_t_project_info")
public class ProjectEntity {

    @TableId("id")
    private String id;

    /**
     * 项目编号，集团内部项目编码
     */
    @TableField("project_code")
    private String projectCode;

    /**
     * 项目名称
     */
    @TableField("project_name")
    private String projectName;

    /**
     * 项目简称
     */
    @TableField("project_ab")
    private String projectAb;


    /**
     * 数据状态标记，默认1 (0无效: 1有效)
     */
    @TableField("i_flag")
    private Boolean iFlag;

}

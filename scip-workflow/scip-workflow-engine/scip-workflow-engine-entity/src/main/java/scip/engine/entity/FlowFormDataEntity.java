package scip.engine.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("flow_form_data")
public class FlowFormDataEntity {

    @TableField("F_Id")
    private String fId;

    @TableField("F_Form_Id")
    private String formId;

    @TableField("F_Form_Data")
    private String formData;
}

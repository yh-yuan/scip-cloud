package scip.engine.model.flowbefore;

import io.swagger.annotations.ApiModelProperty;
import scip.engine.model.flowengine.shuntjson.childnode.Properties;
import scip.model.form.FlowFormVo;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowBeforeInfoVO {
    @ApiModelProperty("流程对象")
    private FlowTaskModel flowTaskInfo = new FlowTaskModel();
    @ApiModelProperty("流程节点")
    private List<FlowTaskNodeModel> flowTaskNodeList = new ArrayList<>();
    @ApiModelProperty("流程经办数据")
    private List<FlowTaskOperatorModel> flowTaskOperatorList = new ArrayList<>();
    @ApiModelProperty("流程已办数据")
    private List<FlowTaskOperatorRecordModel> flowTaskOperatorRecordList = new ArrayList<>();
    @ApiModelProperty("草稿数据")
    private Map<String, Object> draftData;
    @ApiModelProperty("流程json对象")
    private FlowTemplateModel flowTemplateInfo = new FlowTemplateModel();
    @ApiModelProperty("表单对象")
    private FlowFormVo flowFormInfo = new FlowFormVo();
    @ApiModelProperty("表单权限")
    private List<Map<String, Object>> formOperates = new ArrayList<>();
    @ApiModelProperty("表单审批权限")
    private Properties approversProperties = new Properties();
    @ApiModelProperty("表单数据")
    private Map<String, Object> formData = new HashMap<>();
}

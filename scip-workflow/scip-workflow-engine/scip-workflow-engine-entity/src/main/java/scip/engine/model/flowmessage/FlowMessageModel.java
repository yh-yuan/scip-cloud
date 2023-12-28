package scip.engine.model.flowmessage;

import scip.engine.entity.FlowTaskOperatorRecordEntity;
import scip.base.UserInfo;
import scip.engine.enums.FlowMessageEnum;
import scip.engine.model.flowengine.shuntjson.childnode.MsgConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlowMessageModel {
    private String title = "";
    private Integer type =  FlowMessageEnum.wait.getCode();
    private Integer status;
    private MsgConfig msgConfig = new MsgConfig();
    private List<String> userList = new ArrayList<>();
    private Map<String, Object> data = new HashMap<>();
    private Map<String,String> contMsg = new HashMap<>();
    private String  fullName;
    private FlowTaskOperatorRecordEntity recordEntity;
    private UserInfo userInfo;
}

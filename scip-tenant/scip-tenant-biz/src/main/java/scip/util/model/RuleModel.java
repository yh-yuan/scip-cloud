package scip.util.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class RuleModel implements Serializable {

    /**
     * 说明
     */
    private String description;

    /**
     * 规则集合
     */
    private List<RuleModelList> ruleList;

}

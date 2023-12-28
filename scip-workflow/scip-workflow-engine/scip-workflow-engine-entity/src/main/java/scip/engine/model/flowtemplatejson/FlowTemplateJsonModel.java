package scip.engine.model.flowtemplatejson;

import lombok.Data;

@Data
public class FlowTemplateJsonModel {
    private String id;
    private String templateId;
    private String version;
    private String flowTemplateJson;
}

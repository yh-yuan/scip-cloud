package scip.permission.model.authorize;

import lombok.Data;

@Data
public class SaveBatchForm {
    private String[] roleIds;
    private String[] positionIds;
    private String[] userIds;
    private String[] module;
    private String[] button;
    private String[] column;
    private String[] resource;
    private String[] form;
    private String[] engineForm;
    private String[] projectCodes;
    private String[] systemIds;
    private String[] dictionary;
    private String[] dictionarDatay;

    private String tenantId;
}

package scip.permission.model.authorize;

import lombok.Data;

@Data
public class AuthorizeDataUpForm {
    private String objectType;
    private String[] button;
    private String[] column;
    private String[] module;
    private String[] resource;
    private String[] form;

    private String[] projectCodes;
    private String[] systemIds;
}

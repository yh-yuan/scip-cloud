package scip.model;

import lombok.Data;


@Data
public class TenantListVO {

    private String id;
    private String enCode;
    private String fullName;
    private String companyName;
    private Long creatorTime;
    private Long expiresTime;
    private String description;

}

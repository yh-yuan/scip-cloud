package scip.portal.model;

import lombok.Data;

@Data
public class PortalInfoAuthVO {
    private String formData;
    private Integer type;
    private String customUrl;
    private Integer linkType;
}

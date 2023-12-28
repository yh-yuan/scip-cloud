package scip.portal.model;

import lombok.Data;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class PortalCrForm  {

     private String fullName;
     private String enCode;
     private Integer enabledMark;
     private String description;
     private String formData;
     private String category;
     private Long sortCode;
     private Integer type;
     private String customUrl;
     private Integer linkType;

}

package scip.portal.model;

import lombok.Data;

import java.util.List;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class PortalListVO{
    private String id;
    private Long num;
    private String fullName;
    private String enCode;
    private Long creatorTime;
    private String creatorUser;
    private Long lastModifyTime;
    private String lastModifyUser;
    private Integer enabledMark;
    private Long sortCode;
    private List<PortalListVO> children;
}

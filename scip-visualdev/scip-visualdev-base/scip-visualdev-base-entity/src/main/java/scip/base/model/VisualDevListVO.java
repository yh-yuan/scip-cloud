package scip.base.model;

import lombok.Data;

import java.util.List;


@Data
public class VisualDevListVO {
    private String id;
    private Long num;
    private String fullName;
    private Integer state;
    private String enCode;
    private String type;
    private String tables;
    private Long creatorTime;
    private String creatorUser;
    private Long lastModifyTime;
    private String lastModifyUser;
    private Long sortCode;
    private List<VisualDevListVO> children;
}

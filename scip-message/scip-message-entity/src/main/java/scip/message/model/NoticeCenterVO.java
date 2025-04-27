package scip.message.model;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class NoticeCenterVO {

    private String code;

    private String name;

    private String description;

    private Integer count;

    private Integer flowCount;

    private String title;

    private Date creatorTime;

    private Date lastModifyTime;

    private List<NoticeCenterChild> child;

}

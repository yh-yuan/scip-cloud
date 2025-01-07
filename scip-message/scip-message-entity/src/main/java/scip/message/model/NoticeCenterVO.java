package scip.message.model;

import lombok.Data;

import java.util.Date;

@Data
public class NoticeCenterVO {

    private String code;

    private String name;

    private int count;

    private String title;

    private Date creatorTime;

    private Date lastModifyTime;

}

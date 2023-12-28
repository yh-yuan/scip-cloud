package scip.message.model;

import lombok.Data;

@Data
public class MessageInfoVO {
    private String id;
    private String title;
    private Integer type;
    private long lastModifyTime;
    private String creatorUser;
    private Integer isRead;

    private Integer enabledMark;

    /**
     * 发布人员
     */
    private String releaseUser;

    /**
     * 发布时间
     */
    private Long releaseTime;

    private String lastModifyUserId;
}

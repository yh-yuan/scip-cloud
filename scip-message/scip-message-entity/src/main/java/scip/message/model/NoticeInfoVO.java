package scip.message.model;

import lombok.Data;

@Data
public class NoticeInfoVO {
    private String id;
    private String title;
    private String bodyText;
    private String creatorUser;
    private Long lastModifyTime;
    private String toUserIds;

    private String files;

    /**
     * 发布人员
     */
    private String releaseUser;

    /**
     * 发布时间
     */
    private Long releaseTime;
}

package scip.base.model.messagetemplate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 消息模板
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class MessageTemplateListVO implements Serializable {
    @ApiModelProperty("主键")
    private String id;
    @ApiModelProperty("消息类型")
    private String category;
    @ApiModelProperty("模板名称")
    private String fullName;
    private String creatorUser;
    private Date creatorTime;
    private Date lastModifyTime;

    /**
     * 通知方式
     */
    private String noticeMethod;

    /**
     * 标题
     */
    private String title;
    /**
     * 内容
     */
    private String content;
    /**
     * 有效标志
     */
    private Integer enabledMark;

    private String enCode;

    @JsonIgnore
    private Integer isStationLetter;
    @JsonIgnore
    private Integer isEmail;
    @JsonIgnore
    private Integer isWecom;
    @JsonIgnore
    private Integer isDingTalk;
    @JsonIgnore
    private Integer isSms;

    @JsonIgnore
    private String creatorUserId;
}

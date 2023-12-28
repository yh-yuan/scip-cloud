package scip.base.model.messagetemplate;

import lombok.Data;

import java.io.Serializable;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class MessageTemplateVO implements Serializable {
    private String id;
    /**
     * 分类（数据字典）
     */
    private String category;

    /**
     * 模板名称
     */
    private String fullName;

    /**
     * 标题
     */
    private String title;

    /**
     * 是否站内信
     */
    private Integer isStationLetter;

    /**
     * 是否邮箱
     */
    private Integer isEmail;

    /**
     * 是否企业微信
     */
    private Integer isWecom;

    /**
     * 是否钉钉
     */
    private Integer isDingTalk;

    /**
     * 是否短信
     */
    private Integer isSms;

    /**
     * 短信模板ID
     */
    private String smsId;

    /**
     * 模板参数JSON
     */
    private String templateJson;

    /**
     * 内容
     */
    private String content;

    /**
     * 有效标志
     */
    private Integer enabledMark;

    /**
     * 短信模板Id
     */
    private String smsTemplateName;

    private String enCode;
}

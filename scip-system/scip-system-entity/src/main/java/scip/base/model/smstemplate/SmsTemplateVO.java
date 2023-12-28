package scip.base.model.smstemplate;

import lombok.Data;

import java.io.Serializable;

/**
 * 回显短信模板
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class SmsTemplateVO implements Serializable {
    private String id;
    private String templateId;
    private Integer company;
    private String signContent;
    private Integer enabledMark;
    private String fullName;

    private String enCode;
    private String endpoint;
    private String region;
}

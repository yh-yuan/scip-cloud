package scip.base.model.smstemplate;

import lombok.Data;

import java.io.Serializable;

/**
 * 短信列表模型
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class SmsTemplateListVO implements Serializable {
    private String id;
    private String company;
    private Integer enabledMark;
    private String fullName;
    private String enCode;
}

package scip.base.model.smstemplate;

import lombok.Data;

import java.io.Serializable;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class SmsTemplateSelector implements Serializable {
    private String id;
    private String fullName;
    private String enCode;
    private String company;
}

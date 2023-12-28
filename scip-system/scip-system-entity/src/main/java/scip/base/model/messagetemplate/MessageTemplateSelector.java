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
public class MessageTemplateSelector implements Serializable {
    private String id;
    private String fullName;
    private String category;
    private String title;
    private String content;
    private String templateJson;
    private String enCode;
}

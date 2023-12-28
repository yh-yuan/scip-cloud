package scip.base.model.button;

import lombok.Data;

import java.io.Serializable;

/**
 * 按钮
 */
@Data
public class ButtonModel implements Serializable {
    private String id;
    private String parentId;
    private String fullName;
    private String enCode;
    private String icon;
    private String urlAddress;
    private String moduleId;
}

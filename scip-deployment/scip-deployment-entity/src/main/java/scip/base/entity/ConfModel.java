package scip.base.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 配置内容
 */
@Data
public class ConfModel implements Serializable {
    private String id;
    private List<String> dataId;
}

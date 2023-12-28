package scip.base.model.datainterface;

import lombok.Data;

import java.io.Serializable;

/**
 * 数据接口调用返回模型
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class DataInterfaceActionVo implements Serializable {

    private Object data;

}

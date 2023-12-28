package scip.model.employee;

import scip.model.EmployeeModel;
import lombok.Data;

import java.util.List;

/**
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class EmployeeImportVO {
    /**
     * 导入成功条数
     */
    private int snum;
    /**
     * 导入失败条数
     */
    private int fnum;
    /**
     * 导入结果状态(0,成功  1，失败)
     */
    private int resultType;
    /**
     * 失败结果
     */
    private List<EmployeeModel> failResult;

}

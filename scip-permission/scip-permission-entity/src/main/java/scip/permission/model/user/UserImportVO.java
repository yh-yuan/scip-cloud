package scip.permission.model.user;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class UserImportVO implements Serializable {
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
    private List<UserExportExceptionVO> failResult;

}

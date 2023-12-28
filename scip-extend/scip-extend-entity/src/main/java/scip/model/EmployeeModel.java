package scip.model;

import cn.afterturn.easypoi.excel.annotation.Excel;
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
public class EmployeeModel {
    @Excel(name = "工号", isImportField = "true")
    private String enCode;
    @Excel(name = "姓名", isImportField = "true")
    private String fullName;
    @Excel(name = "性别", isImportField = "true")
    private String gender;
    @Excel(name = "部门", isImportField = "true")
    private String departmentName;
    @Excel(name = "职务", isImportField = "true")
    private String positionName;
    @Excel(name = "用工性质", isImportField = "true")
    private String workingNature;
    @Excel(name = "身份证号", isImportField = "true")
    private String idNumber;
    @Excel(name = "联系电话", isImportField = "true")
    private String telephone;
    @Excel(name = "参加工作", isImportField = "true")
    private String attendWorkTime;
    @Excel(name = "出生年月", isImportField = "true")
    private String birthday;
    @Excel(name = "最高学历", isImportField = "true")
    private String education;
    @Excel(name = "所学专业", isImportField = "true")
    private String major;
    @Excel(name = "毕业院校", isImportField = "true")
    private String graduationAcademy;
    @Excel(name = "毕业时间", isImportField = "true")
    private String graduationTime;
    private List<EmployeeModel> list;
    private String creatorTime;
}

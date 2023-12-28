package scip.model.app;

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
public class AppUserVO {
    private AppInfoModel userInfo;
    private List<AppMenuModel> menuList;
    private List<AppFlowFormModel> flowFormList;
    private List<AppDataModel> appDataList;
}

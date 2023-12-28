package scip.engine.model.flowengine;

import scip.engine.entity.FlowTemplateEntity;
import scip.base.vo.PaginationVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlowAppPageModel {
    private List<FlowTemplateEntity> list = new ArrayList<>();
    private PaginationVO paginationVO = new PaginationVO();
}

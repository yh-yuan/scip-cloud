package scip.base.service;


import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.entity.VisualdevEntity;
import scip.base.model.PaginationVisualdev;
import scip.exception.WorkFlowException;

import java.util.List;
import java.util.Map;

/**
 *
 * 可视化开发功能表
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface VisualdevService extends IService<VisualdevEntity> {

    List<VisualdevEntity> getList(PaginationVisualdev paginationVisualdev);

    List<VisualdevEntity> getList();

    VisualdevEntity getInfo(String id);


    Boolean create(VisualdevEntity entity) throws WorkFlowException;

    boolean update(String id, VisualdevEntity entity) throws WorkFlowException;

    void delete(VisualdevEntity entity) throws WorkFlowException;

    /**
     * 根据encode判断是否有相同值
     * @param encode
     * @return
     */
    Integer getObjByEncode (String encode, Integer type);

    /**
     * 根据name判断是否有相同值
     * @param name
     * @return
     */
    Integer getCountByName (String name, Integer type);

    /**
     * 无表生成有表
     * @param entity
     */
    void createTable(VisualdevEntity entity) throws WorkFlowException;

    Map<String,String> getTableNameToKey(String modelId);
}

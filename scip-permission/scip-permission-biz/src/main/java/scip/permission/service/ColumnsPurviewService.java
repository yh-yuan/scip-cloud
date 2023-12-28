package scip.permission.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.permission.entity.ColumnsPurviewEntity;

import java.util.List;

/**
 * 模块列表权限业务类
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface ColumnsPurviewService extends IService<ColumnsPurviewEntity> {

    /**
     * 通过moduleId获取列表权限
     *
     * @param moduleId
     * @return
     */
    ColumnsPurviewEntity getInfo(String moduleId);

    /**
     * 判断是保存还是编辑
     *
     * @param id
     * @param entity
     * @return
     */
    boolean update(String id, ColumnsPurviewEntity entity);
}

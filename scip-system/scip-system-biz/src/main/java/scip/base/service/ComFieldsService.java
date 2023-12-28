package scip.base.service;


import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.entity.ComFieldsEntity;

import java.util.List;

/**
 *
 * 常用字段表
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface ComFieldsService extends IService<ComFieldsEntity> {

    List<ComFieldsEntity> getList();

    ComFieldsEntity getInfo(String id);

    void create(ComFieldsEntity entity);

    boolean update(String id, ComFieldsEntity entity);

    /**
     * 验证名称
     *
     * @param fullName 名称
     * @param id       主键值
     * @return
     */
    boolean isExistByFullName(String fullName, String id);

    void delete(ComFieldsEntity entity);
}

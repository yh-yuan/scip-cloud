package scip.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.model.entity.BigDataEntity;
import scip.base.Pagination;
import scip.exception.WorkFlowException;

import java.util.List;

/**
 * 大数据测试
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface BigDataService extends IService<BigDataEntity> {

    /**
     * 列表
     *
     * @param pagination 分页参数
     * @return
     */
    List<BigDataEntity> getList(Pagination pagination);

    /**
     * 创建
     * @param insertCount           添加数量
     * @throws WorkFlowException
     */
    void create(int insertCount) throws WorkFlowException;
}

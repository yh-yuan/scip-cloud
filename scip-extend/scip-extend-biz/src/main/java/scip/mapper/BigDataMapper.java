package scip.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import scip.model.entity.BigDataEntity;

/**
 * 大数据测试
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface BigDataMapper extends BaseMapper<BigDataEntity> {

    Integer maxCode();

}

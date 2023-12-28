package scip.base.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import scip.base.entity.DictionaryDataEntity;
import org.apache.ibatis.annotations.Param;

/**
 * 字典数据
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface DictionaryDataMapper extends BaseMapper<DictionaryDataEntity> {

    DictionaryDataEntity getByTypeDataCode(@Param("typeCode") String typeCode, @Param("dataCode") String dataCode);

}

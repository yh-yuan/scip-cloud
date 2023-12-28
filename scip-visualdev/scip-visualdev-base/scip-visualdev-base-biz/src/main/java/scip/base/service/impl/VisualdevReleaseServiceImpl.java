package scip.base.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.base.entity.VisualdevReleaseEntity;
import scip.base.mapper.VisualdevReleaseMapper;
import scip.base.service.VisualdevReleaseService;
import org.springframework.stereotype.Service;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Service
public class VisualdevReleaseServiceImpl extends ServiceImpl<VisualdevReleaseMapper, VisualdevReleaseEntity> implements VisualdevReleaseService {

	@Override
	public long beenReleased(String id) {
		QueryWrapper<VisualdevReleaseEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().eq(VisualdevReleaseEntity::getId, id);
		return this.count(queryWrapper);
	}
}

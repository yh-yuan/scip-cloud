package scip.base.service;

import scip.base.entity.BaseApiEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.model.baseApi.vo.PaginationModuleApiVO;

import java.util.List;
import java.util.Map;

public interface BaseApiService extends IService<BaseApiEntity>{


    List<Map<String, Object>>getList(PaginationModuleApiVO pagination);
}

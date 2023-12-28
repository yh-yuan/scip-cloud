package scip.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.model.entity.OrderEntryEntity;
import scip.mapper.OrderEntryMapper;
import scip.service.OrderEntryService;
import org.springframework.stereotype.Service;

/**
 * 订单明细
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Service
public class OrderEntryServiceImpl extends ServiceImpl<OrderEntryMapper, OrderEntryEntity> implements OrderEntryService {

}

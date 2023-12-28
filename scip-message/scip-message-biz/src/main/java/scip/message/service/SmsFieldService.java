
package scip.message.service;

import com.baomidou.mybatisplus.extension.service.IService;

import java.util.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import scip.message.entity.SmsFieldEntity;
import scip.message.model.messagetemplateconfig.*;

/**
 *
 * 消息模板（新）
 * 版本： V3.2.0
 * 版权： scip
 * 作者： scip开发平台组
 * 日期： 2022-08-18
 */
public interface SmsFieldService extends IService<SmsFieldEntity> {

	QueryWrapper<SmsFieldEntity> getChild(MessageTemplateConfigPagination pagination, QueryWrapper<SmsFieldEntity> smsFieldQueryWrapper);

	SmsFieldEntity getInfo(String id);

	List<SmsFieldEntity> getDetailListByParentId(String id);

	List<SmsFieldEntity> getParamList(String id,List<String> params);

	Map<String,Object> getParamMap(String templateId,Map<String,Object> map);
}

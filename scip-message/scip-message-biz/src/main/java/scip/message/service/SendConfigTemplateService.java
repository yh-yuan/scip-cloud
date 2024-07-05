
package scip.message.service;


import com.baomidou.mybatisplus.extension.service.IService;


import java.util.*;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import scip.message.entity.SendConfigTemplateEntity;
import scip.message.entity.TemplateParamEntity;
import scip.message.model.sendmessageconfig.SendMessageConfigPagination;

/**
 * 消息发送配置
 * 版本： V3.2.0
 * 版权： scip
 * 作者： scip开发平台组
 * 日期： 2022-08-19
 */
public interface SendConfigTemplateService extends IService<SendConfigTemplateEntity> {

    QueryWrapper<SendConfigTemplateEntity> getChild(SendMessageConfigPagination pagination, QueryWrapper<SendConfigTemplateEntity> sendConfigTemplateQueryWrapper);

    SendConfigTemplateEntity getInfo(String id);

    List<SendConfigTemplateEntity> getDetailListByParentId(String id);

    List<SendConfigTemplateEntity> getDetailListByAccoutId(String id);
    /**
     * 根据消息发送配置id获取启用的配置模板
     * @param id
     * @return
     */
    List<SendConfigTemplateEntity> getConfigTemplateListByConfigId(String id);

    boolean isUsedAccount(String accountId);

    boolean isUsedTemplate(String templateId);
}

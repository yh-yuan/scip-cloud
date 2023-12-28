
package scip.message.service;

import com.baomidou.mybatisplus.extension.service.IService;


import java.util.*;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import scip.message.entity.SendConfigRecordEntity;
import scip.message.model.sendconfigrecord.*;

/**
 * 发送配置使用记录
 * 版本： V3.2.0
 * 版权： scip
 * 作者： scip开发平台组
 * 日期： 2022-09-21
 */
public interface SendConfigRecordService extends IService<SendConfigRecordEntity> {


    List<SendConfigRecordEntity> getList(SendConfigRecordPagination sendConfigRecordPagination);

    List<SendConfigRecordEntity> getTypeList(SendConfigRecordPagination sendConfigRecordPagination, String dataType);


    SendConfigRecordEntity getInfo(String id);

    SendConfigRecordEntity getRecord(String sendConfigId, String usedId);

    void delete(SendConfigRecordEntity entity);

    void create(SendConfigRecordEntity entity);

    boolean update(String id, SendConfigRecordEntity entity);

//  子表方法

    //列表子表数据方法

    //验证表单
    boolean checkForm(SendConfigRecordForm form, int i);
}

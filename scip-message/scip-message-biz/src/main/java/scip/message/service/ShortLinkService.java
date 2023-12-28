
package scip.message.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.message.entity.ShortLinkEntity;

/**
 *
 * 消息模板（新）
 * 版本： V3.2.0
 * 版权： scip
 * 作者： scip开发平台组
 * 日期： 2022-08-18
 */
public interface ShortLinkService extends IService<ShortLinkEntity> {

    String shortLink (String link);

    ShortLinkEntity getInfoByLink(String link);
}

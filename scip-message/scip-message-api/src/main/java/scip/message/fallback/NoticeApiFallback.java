package scip.message.fallback;

import org.springframework.stereotype.Component;
import scip.message.NoticeApi;
import scip.message.entity.MessageEntity;
import scip.message.model.*;

import java.util.List;

/**
 * 调用系统消息Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class NoticeApiFallback implements NoticeApi {


    @Override
    public List<NoticeCenterVO> noticeCenter(String dictionaryTypeCode, String userId) {
        return null;
    }

    @Override
    public NoticeCenterNmVO noticeNum(String dictionaryTypeCode, String userId) {
        return null;
    }

    @Override
    public NoticeCenterNmVO noticeDetailNum(String dictionaryTypeCode, String code, String userId) {
        return null;
    }

    @Override
    public void toReadNotice(String taskOperatorId) {
    }

    @Override
    public List<NoticeDetailVO> noticeList(PaginationMessage pagination) {
        return null;
    }

    @Override
    public void doReadForMobile(PaginationMessage pagination) {

    }

    @Override
    public List<MessageEntity> getNoticeList() {
        return null;
    }

    @Override
    public void sentMessage(SentMessageModel sentMessageModel) {

    }

    @Override
    public List<MessageEntity> getDashboardUnReadNoticeList() {
        return null;
    }
}


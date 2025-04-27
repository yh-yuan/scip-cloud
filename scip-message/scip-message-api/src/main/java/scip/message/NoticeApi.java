package scip.message;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import scip.message.entity.MessageEntity;
import scip.message.fallback.NoticeApiFallback;
import scip.message.model.*;
import scip.utils.FeignName;

import java.util.List;

/**
 * 调用系统消息Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.MESSAGE_SERVER_NAME, fallback = NoticeApiFallback.class)
public interface NoticeApi {

    /**
     * 消息中心
     * @return
     */
    @GetMapping("/noticeCenter/{dictionaryTypeCode}")
    List<NoticeCenterVO> noticeCenter(
            @PathVariable("dictionaryTypeCode") String dictionaryTypeCode,
            @RequestParam("userId") String userId);

    /**
     * 消息中心数量
     * @return
     */
    @GetMapping("/noticeNum/{dictionaryTypeCode}")
    NoticeCenterNmVO noticeNum(
            @PathVariable("dictionaryTypeCode") String dictionaryTypeCode,
            @RequestParam("userId") String userId);

    /**
     * 消息中心数量
     * @return
     */
    @GetMapping("/noticeDetailNum/{dictionaryTypeCode}/{code}")
    NoticeCenterNmVO noticeDetailNum(
            @PathVariable("dictionaryTypeCode") String dictionaryTypeCode,
            @PathVariable("code") String code,
            @RequestParam("userId") String userId);

    /**
     * 根据流程经办id更新消息表为已阅读
     * @return
     */
    @PostMapping("/toReadNotice/{taskOperatorId}")
    void toReadNotice(@PathVariable("taskOperatorId") String taskOperatorId);

    /**
     * 消息中心列表消息明细
     * @return
     */
    @PostMapping("/noticeList")
    List<NoticeDetailVO> noticeList(@RequestBody PaginationMessage pagination);

    /**
     * 消息中心列表消息
     * @return
     */
    @PostMapping("/doReadForMobile")
    void doReadForMobile(@RequestBody PaginationMessage pagination);

    /**
     * 列表（通知公告）
     *
     * @return
     */
    @GetMapping("/GetNoticeList")
    List<MessageEntity> getNoticeList();

    /**
     * 发送消息
     * @param sentMessageModel
     * @return
     */
    @PostMapping("/SentMessage")
    void sentMessage(@RequestBody SentMessageModel sentMessageModel);

    @PostMapping("/getDashboardUnReadNoticeList")
    public List<MessageEntity> getDashboardUnReadNoticeList();
}

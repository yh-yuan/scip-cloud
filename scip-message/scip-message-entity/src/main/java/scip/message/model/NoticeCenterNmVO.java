package scip.message.model;

import lombok.Data;

@Data
public class NoticeCenterNmVO {
    /** 待阅 */
    private int unReadCount;
    /** 待处理 */
    private int workFlowCount;
    /** 通知 */
    private int noticeCount;
}

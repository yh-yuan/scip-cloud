package scip.message.model;

import lombok.Data;

@Data
public class MessageReceiveModel {

    private String keyword;

    private String type;

    private String isRead;

    private String userId;

    private long pageSize;

    private long offset;

}

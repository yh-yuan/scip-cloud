package scip.entity;

import lombok.Data;

@Data
public class WxMsg {

    private String touser;
    private Integer subType;
    private String data;
}

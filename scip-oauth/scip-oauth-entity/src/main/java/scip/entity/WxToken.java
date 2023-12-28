package scip.entity;

import lombok.Data;

@Data
public class WxToken {
    private String openid;
    private String session_key;
    private String unionid;
    private Integer errcode;
    private String errmsg;

}

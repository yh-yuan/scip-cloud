package scip.model.login;

import lombok.Data;

@Data
public class LoginVO {

    private String token;
    private String account;
    private String realName;
}

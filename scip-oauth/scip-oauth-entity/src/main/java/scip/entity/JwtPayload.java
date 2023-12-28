package scip.entity;

import com.alibaba.fastjson.JSONArray;
import lombok.Data;

@Data
public class JwtPayload {

    private String user_id;

    private String user_name;

    private JSONArray scope = new JSONArray();

    private JSONArray authorities = new JSONArray();

    private String client_id = "admin";

    private String token;

    public JwtPayload(String user_id, String user_name, String token) {
        this.user_id = user_id;
        this.user_name = user_name;
        this.token = token;
        this.scope.add("all");
        this.authorities.add("authorities");
    }
}

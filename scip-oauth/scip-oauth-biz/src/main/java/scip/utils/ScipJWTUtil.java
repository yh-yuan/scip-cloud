package scip.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import scip.entity.JwtPayload;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class ScipJWTUtil {

    private final static String secretKey = "ems-secret-sribs";

    private final static Duration expiration = Duration.ofDays(7);

    public static String generate(String user_id, String user_name, String token) throws Exception {
        JwtPayload jwtPayload = new JwtPayload(user_id, user_name, token);
        Date expiryDate = new Date(System.currentTimeMillis() + expiration.toMillis());
        Map<String, Object> map = Obj2Map(jwtPayload);

        String accessToken = Jwts.builder()
                .setClaims(map)
                .setIssuedAt(new Date()) // 设置JWT签发时间
                .setExpiration(expiryDate)  // 设置过期时间
                .signWith(SignatureAlgorithm.HS512, secretKey) // 设置加密算法和秘钥
                .compact();
        return accessToken;
    }

    public static Map<String,Object> Obj2Map(Object obj) throws Exception {
        Map<String,Object> map=new HashMap<String, Object>();
        Field[] fields = obj.getClass().getDeclaredFields();
        for(Field field:fields){
            field.setAccessible(true);
            map.put(field.getName(), field.get(obj));
        }
        return map;
    }
}

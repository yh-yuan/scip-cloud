package scip.utils;

import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import io.jsonwebtoken.Jwt;
import scip.model.JwtVO;

import java.util.Date;
import java.util.Optional;

/**
 *
 * @author
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public class JwtUtil {


    /**
     * 获取jwt中的携带的Redis的token
     * @param token
     * @return
     */
    public static String getRealToken(String token) {
        String realToken;
        try {
            SignedJWT sjwt = SignedJWT.parse(token.split(" ")[1]);
            JWTClaimsSet claims = sjwt.getJWTClaimsSet();
            realToken =  String.valueOf(claims.getClaim("token"));
            return realToken;
        } catch (Exception e) {
            return realToken = null;
        }
    }

    public static String getUserId(String token) {
        String userId = null;
        try {
            SignedJWT sjwt = SignedJWT.parse(token.split(" ")[1]);
            JWTClaimsSet claims = sjwt.getJWTClaimsSet();
            userId =  String.valueOf(claims.getClaim("user_id"));
            return userId;
        } catch (Exception e) {
            return userId;
        }
    }

    /**
     * 获取jwt中的过期时间
     * @param token
     * @return
     */
    public static Date getExp(String token){
        Date date;
        try {
            SignedJWT sjwt = SignedJWT.parse(token.split(" ")[1]);
            JWTClaimsSet claims = sjwt.getJWTClaimsSet();
            date = (Date)claims.getClaim("exp");
            return date;
        } catch (Exception e) {
            return date = null;
        }
    }

    public static void main(String[] args) {
        String token = "bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VyX2lkIjpudWxsLCJ1c2VyX25hbWUiOiJ0ZXN0QDEyMyIsInNjb3BlIjpbImFsbCJdLCJleHAiOjE2Nzk1MDM3OTAsImF1dGhvcml0aWVzIjpbImFhIl0sImp0aSI6IjAwOTZkODc5LWRmMWMtNDI5Yy04OGI2LTcyYzRhZDU2NmRlOCIsImNsaWVudF9pZCI6ImFkbWluIiwidG9rZW4iOm51bGx9.WKun7FX5pDKGsOFPh1q1uxrObABZ4k4WuLfC968ZEBuRJIpvs3rjnfmJB0U_N0Jym20VD1UFJL4K6bCbda-pKtzzuw0Bm1cr9vZNeJ_BjT-LvhS2Wx1QzyhNadyw6p4wkJ7PjccVLsNGmjHfVxRRwQ18RF1_UhMhFOp4qxyfr4x8ir5p2ppVp5C3RzA-gMLMiu7kILeS0DsHl8i3cIBwZK9DvxODy2LfGA_neKP70ObU2YRszQXyKlBHsa94ACI9r_7OyqNcA7nzUJzH6asdQh0XQKIiNSxrQ_0JbrSiZe0jeVVt0PwKpQIfdJW57oiZIlMizetCgsmtoktdaeYPsw";
        String test = getRealToken(token);
        System.out.println(test);
    }

    /**
     * 获取jwt中是否系统管理员、租户id、用户姓名、用户id、过期时间
     *
     * @param token
     * @return UserInfo
     */
    public static JwtVO getUserInfo(String token) {
        JwtVO tokenInfo = new JwtVO();
        try {
            SignedJWT sjwt = SignedJWT.parse(token.split(" ")[1]);
            JWTClaimsSet claims = sjwt.getJWTClaimsSet();

          //  Boolean isAdministrator = (Boolean) claims.getClaim("isAdministrator");
            String tenantId = (String) claims.getClaim("tenantId");
            String tenantName = (String) claims.getClaim("tenantName");
            String userName = (String) claims.getClaim("user_name");
            String userId = (String) claims.getClaim("user_id");
       //     Date overdueTime = (Date) claims.getClaim("exp");
       //     Integer singleLogin = Integer.parseInt(String.valueOf(claims.getClaim("singleLogin")));
      //      String realToken = String.valueOf(claims.getClaim("scip"));

          //  tokenInfo.setIsAdministrator(Optional.ofNullable(isAdministrator).orElse(false));
            tokenInfo.setTenantId(Optional.ofNullable(tenantId).orElse(""));
            tokenInfo.setTenantName(Optional.ofNullable(tenantName).orElse(""));
            tokenInfo.setUserName(userName);
            tokenInfo.setUserId(userId);

            return tokenInfo;
        } catch (Exception e) {
            return tokenInfo;
        }
    }


}

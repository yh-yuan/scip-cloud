package scip.utils;

import scip.permission.entity.UserEntity;


/**
 *
 * @author scip开发平台组
 * @copyright 上海建科
 */
public class LoginHolder {


    private static final ThreadLocal<UserEntity> USER_CACHE = new ThreadLocal<>();

    public static UserEntity getUserEntity(){
        return USER_CACHE.get();
    }

    public static void setUserEntity(UserEntity userEntity){
        USER_CACHE.set(userEntity);
    }

    public static void clearUserEntity(){
        USER_CACHE.remove();
    }
}

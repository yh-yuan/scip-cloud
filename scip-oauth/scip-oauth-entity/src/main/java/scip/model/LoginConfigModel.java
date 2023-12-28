package scip.model;

import lombok.Data;

import java.util.List;


/**
 * 通用登录配置
 * 是否跳转
 * 第三方登录配置
 *
 * @author scip开发平台组
 * @copyright 上海建科
 */
@Data
public class LoginConfigModel<T> {

    /**
     * 是否跳转
     */
    private boolean redirect = false;

    /**
     * 跳转URL地址
     */
    private String url;

    /**
     * 跳转登录轮询票据
     */
    private String ticketParams;


    /**
     * 第三方登录列表
     */
    List<T> socialsList;


}

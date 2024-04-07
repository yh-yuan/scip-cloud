package scip.base.ZY.dto;

import lombok.Data;

@Data
public class FeignResponse {

//  (notes = "响应码 200: 成功，其他: 异常")
    private Integer code;

// (notes = "异常描述信息")
    private String msg;

//   (notes = "返回的数据")
    private  Object data;
}

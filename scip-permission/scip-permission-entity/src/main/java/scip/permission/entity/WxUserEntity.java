package scip.permission.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName(value = "r_wx_user")
public class WxUserEntity {

    @TableId("F_User_Id")
    private String fUserId;

    @TableField("F_Wx_Id")
    private String fWxId;

    @TableField("F_Code")
    private String fCode;
}

package scip.permission.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 用户派拉关联表
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@TableName(value = "base_user_para")
public class UserPara {
    @TableId(value = "id", type = IdType.AUTO)
    private  Long id;
    @TableField("para_account")
    private String paraAccount;

    @TableField("land_account")
    private String landAccount;

}

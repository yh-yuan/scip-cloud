package scip.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 *
 * Contract
 * 版本： V3.0.0
 * 版权： 上海建科(https://www.scipsoft.com)
 * 作者： scip
 * 日期： 2020-12-31
 */
@Data
@TableName("test_contract")
public class ContractEntity implements Serializable {

    @TableId("F_ID")
    private String id;

    @TableField("F_CONTRACTNAME")
    private String contractName;


    @TableField("F_MYTELEPHONE")
    private String mytelePhone;

    @TableField("F_FILEJSON")
    private String fileJson;

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

}

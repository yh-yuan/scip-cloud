package scip.model;




import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class TenantPage {

    private String startTime;
    private String endTime;
    private String keyword;
    private long pageSize=20;
    @ApiModelProperty(hidden = true)
    private String sort="desc";
    @ApiModelProperty(hidden = true)
    private String sidx="";
    private long currentPage=1;
    @ApiModelProperty(hidden = true)
    private Long total;

    public <T> List<T> setData(List<T> data, long records) {
        this.total = records;
        return data;
    }

}

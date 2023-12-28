package scip.base.model;


import scip.base.Pagination;
import lombok.Data;

@Data
public class PaginationVisualdev extends Pagination {
   private Integer type=1;
   private String keyword="";
   /**
    *0-在线开发(无表)，1-表单设计(有表)
    */
   private String  model="0";
   /**
    * 分类
    */
   private String category;
}

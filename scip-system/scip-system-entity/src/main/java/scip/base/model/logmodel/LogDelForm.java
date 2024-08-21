package scip.base.model.logmodel;

import lombok.Data;
import org.springframework.web.bind.annotation.PathVariable;

@Data
public class LogDelForm  {
    private String[] ids;
    String  category;
}


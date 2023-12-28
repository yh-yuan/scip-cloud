package scip.model.document;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;

@Data
public class DocumentUploader implements Serializable {
    private String parentId;
    private MultipartFile file;
}

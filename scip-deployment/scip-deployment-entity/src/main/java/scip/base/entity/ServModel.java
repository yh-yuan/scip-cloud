package scip.base.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 服务名称
 */
@Data
public class ServModel implements Serializable {
    private String serviceName;
    private String ip;
    private Integer port;
    private String accessToken;
    private Boolean enabled;
    private String nacosAddr;
    private String namespace;
}

package net.benyghil.smartcaidatbackend.shared.conf;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "storage")
public class StorageProperties {
    private String type; // LOCAL ou MINIO

    private Local local = new Local();
    private Minio minio = new Minio();

    public static class Local {
        private String basePath;

        // getters & setters
        public String getBasePath() { return basePath; }
        public void setBasePath(String basePath) { this.basePath = basePath; }
    }

    public static class Minio {
        private String url;
        private String bucket;
        private String accessKey;
        private String secretKey;

        // getters & setters
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        public String getBucket() { return bucket; }
        public void setBucket(String bucket) { this.bucket = bucket; }
        public String getAccessKey() { return accessKey; }
        public void setAccessKey(String accessKey) { this.accessKey = accessKey; }
        public String getSecretKey() { return secretKey; }
        public void setSecretKey(String secretKey) { this.secretKey = secretKey; }
    }

    // Getters & setters
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Local getLocal() { return local; }
    public Minio getMinio() { return minio; }
}

package net.benyghil.smartcaidatbackend.shared.conf;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MinioConfig {

    @Value("${storage.minio.url}")
    private String minioUrl;

    @Value("${storage.minio.access-key}")
    private String accessKey;

    @Value("${storage.minio.secret-key}")
    private String secretKey;

    @Bean
    public MinioClient minioClient() throws Exception {
        System.out.println("access key minio");
        System.out.println("access key: " + accessKey);

        System.out.println("url minio");
        System.out.println("url : " + minioUrl);

        System.out.println("secretKey minio");
        System.out.println("secretKey : " + secretKey);

        MinioClient client = MinioClient.builder()
                .endpoint(minioUrl)
                .credentials(accessKey, secretKey)
                .build();

        // Vérifier si le bucket existe
        boolean found = client.bucketExists(BucketExistsArgs.builder().bucket("smartcaidat").build());
        if (!found) {
            client.makeBucket(MakeBucketArgs.builder().bucket("smartcaidat").build());
            System.out.println("✅ Bucket créé : smartcaidat");
        } else {
            System.out.println("ℹ️ Bucket existe déjà : smartcaidat");
        }

        return client;
    }
}

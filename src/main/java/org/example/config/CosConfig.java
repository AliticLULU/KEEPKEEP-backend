package org.example.config;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.region.Region;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CosConfig {

    private static final String SECRET_ID = "AKIDHaP5ZorfGckdJkw86qMeM6cuSMGxQffR";
    private static final String SECRET_KEY = "aJo5D7m4NTbX0UlodFepmUzIND9sfIht";
    private static final String REGION = "ap-chengdu";
    private static final String BUCKET_NAME = "keepkeep-1327987172";

    @Bean
    public COSClient cosClient() {
        COSCredentials cred = new BasicCOSCredentials(SECRET_ID, SECRET_KEY);
        ClientConfig clientConfig = new ClientConfig(new Region(REGION));
        return new COSClient(cred, clientConfig);
    }

    public static String getBucketName() {
        return BUCKET_NAME;
    }

    public static String getBaseUrl() {
        return "https://" + BUCKET_NAME + ".cos." + REGION + ".myqcloud.com";
    }
}

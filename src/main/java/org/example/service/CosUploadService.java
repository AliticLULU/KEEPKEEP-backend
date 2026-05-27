package org.example.service;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.exception.CosClientException;
import com.qcloud.cos.exception.CosServiceException;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.model.PutObjectResult;
import org.example.config.CosConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class CosUploadService {

    @Autowired
    private COSClient cosClient;

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "webp", "gif");
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    private static final String AVATAR_PREFIX = "avatars/";

    public String uploadAvatar(MultipartFile file) throws Exception {
        // 检查文件是否为空
        if (file == null || file.isEmpty()) {
            throw new Exception("请选择要上传的图片");
        }

        // 检查文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new Exception("图片大小不能超过5MB");
        }

        // 检查文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new Exception("文件名无效");
        }
        
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new Exception("只支持jpg、jpeg、png、webp、gif格式的图片");
        }

        // 生成文件路径：avatars/2024/01/15/uuid.ext
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String fileName = UUID.randomUUID().toString() + "." + extension;
        String key = AVATAR_PREFIX + datePath + "/" + fileName;

        // 上传文件
        try (InputStream inputStream = file.getInputStream()) {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(file.getContentType());

            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    CosConfig.getBucketName(), key, inputStream, metadata);
            
            PutObjectResult result = cosClient.putObject(putObjectRequest);
            
            return CosConfig.getBaseUrl() + "/" + key;
        } catch (CosServiceException e) {
            throw new Exception("COS服务错误: " + e.getMessage());
        } catch (CosClientException e) {
            throw new Exception("COS客户端错误: " + e.getMessage());
        }
    }

    public boolean deleteFile(String url) {
        if (url == null || !url.contains(CosConfig.getBucketName())) {
            return false;
        }
        
        String key = url.substring(CosConfig.getBaseUrl().length() + 1);
        
        try {
            cosClient.deleteObject(CosConfig.getBucketName(), key);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

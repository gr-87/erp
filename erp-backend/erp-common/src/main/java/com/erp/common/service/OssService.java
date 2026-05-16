package com.erp.common.service;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.comm.SignVersion;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.PutObjectResult;
import com.erp.common.config.OssProperties;
import com.erp.common.exception.BusinessException;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 阿里云 OSS 服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OssService {

    private final OssProperties ossProperties;
    private OSS ossClient;

    @PostConstruct
    public void init() {
        // 创建ClientConfiguration实例
        ClientBuilderConfiguration clientBuilderConfiguration = new ClientBuilderConfiguration();
        // 设置v4签名
        clientBuilderConfiguration.setSignatureVersion(SignVersion.V4);
        
        // 创建OSSClient实例
        ossClient = OSSClientBuilder.create()
                .endpoint("https://" + ossProperties.getEndpoint())
                .credentialsProvider(new com.aliyun.oss.common.auth.CredentialsProvider() {
                    @Override
                    public void setCredentials(com.aliyun.oss.common.auth.Credentials credentials) {
                    }
                    @Override
                    public com.aliyun.oss.common.auth.Credentials getCredentials() {
                        return new com.aliyun.oss.common.auth.Credentials() {
                            @Override
                            public String getAccessKeyId() {
                                return ossProperties.getAccessKeyId();
                            }
                            @Override
                            public String getSecretAccessKey() {
                                return ossProperties.getAccessKeySecret();
                            }
                            @Override
                            public String getSecurityToken() {
                                return null;
                            }
                            @Override
                            public boolean useSecurityToken() {
                                return false;
                            }
                        };
                    }
                })
                .clientConfiguration(clientBuilderConfiguration)
                .region("cn-hangzhou")
                .build();
        
        log.info("OSS Client initialized successfully");
    }

    @PreDestroy
    public void destroy() {
        if (ossClient != null) {
            ossClient.shutdown();
            log.info("OSS Client closed");
        }
    }

    /**
     * 上传文件
     * @param file 文件
     * @param folder 文件夹（如：avatar, goods, etc.）
     * @return 文件访问 URL
     */
    public String uploadFile(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // 生成文件路径: folder/yyyy/MM/dd/uuid.ext
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String fileName = UUID.randomUUID().toString().replace("-", "") + extension;
        String objectName = folder + "/" + datePath + "/" + fileName;

        try {
            // 创建PutObjectRequest对象
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossProperties.getBucketName(), 
                    objectName, 
                    file.getInputStream()
            );
            
            // 上传文件
            PutObjectResult result = ossClient.putObject(putObjectRequest);

            // 返回文件访问 URL
            String url = "https://" + ossProperties.getBucketName() + "." + ossProperties.getEndpoint() + "/" + objectName;
            log.info("File uploaded successfully: {}, ETag: {}", url, result.getETag());
            return url;
        } catch (IOException e) {
            log.error("Failed to upload file", e);
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 删除文件
     * @param fileUrl 文件 URL
     */
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return;
        }

        try {
            // 从 URL 中提取 objectName
            String prefix = "https://" + ossProperties.getBucketName() + "." + ossProperties.getEndpoint() + "/";
            if (fileUrl.startsWith(prefix)) {
                String objectName = fileUrl.substring(prefix.length());
                ossClient.deleteObject(ossProperties.getBucketName(), objectName);
                log.info("File deleted successfully: {}", objectName);
            }
        } catch (Exception e) {
            log.error("Failed to delete file: {}", fileUrl, e);
        }
    }
}

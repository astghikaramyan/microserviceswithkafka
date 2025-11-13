package com.example.resource.config;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.example.resource.entity.StorageType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author jabkevich
 */

@Configuration
public class S3Config {

    @Value("${s3.endpoint}")
    private String endpoint;
    @Value("${s3.access-key}")
    private String accessKey;
    @Value("${s3.secret-key}")
    private String secretKey;
//
//    @Value("${s3.bucket}")
//    private String bucketName;

    @Bean
    public AmazonS3 amazonS3() {
        AmazonS3 client = AmazonS3ClientBuilder.standard()
                .withEndpointConfiguration(
                        new AwsClientBuilder.EndpointConfiguration(endpoint, "us-east-1"))
                .withCredentials(
                        new AWSStaticCredentialsProvider(
                                new BasicAWSCredentials(accessKey, secretKey)))
                .withPathStyleAccessEnabled(true)
                .build();

        if (!client.doesBucketExistV2(StorageType.STAGING.getBucketName())) {
            client.createBucket(StorageType.STAGING.getBucketName());
        }
        if (!client.doesBucketExistV2(StorageType.PERMANENT.getBucketName())) {
            client.createBucket(StorageType.PERMANENT.getBucketName());
        }


        return client;
    }
}
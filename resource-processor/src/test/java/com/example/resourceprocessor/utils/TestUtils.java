package com.example.resourceprocessor.utils;

import com.example.resourceprocessor.model.Mp3Metadata;
import org.springframework.core.io.ClassPathResource;

/**
 * @author jabkevich
 */
public class TestUtils {

    private final static String SAMPLE_PATH = "samples";

    public final static String VALID_SAMPLE_WITH_REQUIRED_TAGS = "valid-sample-with-required-tags.mp3";

    public final static Mp3Metadata RESULT_OF_VALID_SAMPLE_WITH_REQUIRED_TAGS = new Mp3Metadata(
            "Test Title",
            "Test Artist",
            "Test Album",
            "00:08",
            "2025"
    );

    private TestUtils(){}


    public static byte[] readFile(String fileName) {
        ClassPathResource resource = new ClassPathResource(SAMPLE_PATH + "/" + fileName);
        return toRuntimeEx(()->resource.getInputStream().readAllBytes());
    }

    public static Mp3Metadata gatDefaultSample(){
        return RESULT_OF_VALID_SAMPLE_WITH_REQUIRED_TAGS;
    }

    private static <T> T toRuntimeEx(Callback<T> callback) {
        try {
            return callback.call();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }



    @FunctionalInterface
    interface Callback<T> {
        T call() throws Exception;
    }

}

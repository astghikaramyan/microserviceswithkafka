package com.example.resourceprocessor.unit.extractor;

import com.example.resourceprocessor.extractor.MetadataExtractor;
import com.example.resourceprocessor.model.Mp3Metadata;
import com.example.resourceprocessor.utils.TestUtils;
import org.junit.jupiter.api.Test;

import static com.example.resourceprocessor.utils.TestUtils.VALID_SAMPLE_WITH_REQUIRED_TAGS;
import static com.example.resourceprocessor.utils.TestUtils.gatDefaultSample;
import static org.junit.jupiter.api.Assertions.*;
/**
 * @author jabkevich
 */

class TikaMetadataExtractorUnitTest {
    private final MetadataExtractor extractor = new TikaMetadataExtractor();

    @Test
    void extract() {
        byte[] file = TestUtils.readFile(VALID_SAMPLE_WITH_REQUIRED_TAGS);
        Mp3Metadata res = extractor.extract(file);
        assertEquals(TestUtils.gatDefaultSample(), res);
    }
}
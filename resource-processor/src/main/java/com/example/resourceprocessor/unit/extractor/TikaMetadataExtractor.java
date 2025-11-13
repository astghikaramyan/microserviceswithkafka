package com.example.resourceprocessor.unit.extractor;


/**
 * @author jabkevich
 */

import com.example.resourceprocessor.extractor.MetadataExtractor;
import com.example.resourceprocessor.model.Mp3Metadata;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.DublinCore;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.XMPDM;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.mp3.Mp3Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Component;
import org.xml.sax.SAXException;

import java.io.ByteArrayInputStream;
import java.io.IOException;


/**
 * Реализация MetadataExtractor на основе Apache Tika.
 */
@Component
public class TikaMetadataExtractor implements MetadataExtractor {

    @Override
    public Mp3Metadata extract(byte[] audioBytes) {
        try (var stream = new ByteArrayInputStream(audioBytes)) {
            var handler = new BodyContentHandler();
            var metadata = new Metadata();
            var parseContext = new ParseContext();
            var parser = new Mp3Parser();

            parser.parse(stream, handler, metadata, parseContext);

            String title    = metadata.get(DublinCore.TITLE);
            String artist   = metadata.get(XMPDM.ARTIST);
            String album    = metadata.get(XMPDM.ALBUM);
            String duration = formatDuration(metadata.get(XMPDM.DURATION));
            String year     = metadata.get(XMPDM.RELEASE_DATE);

            return new Mp3Metadata(
                    title    != null ? title    : "",
                    artist   != null ? artist   : "",
                    album    != null ? album    : "",
                    duration != null ? duration : "00:00",
                    year     != null ? year     : ""
            );

        } catch (IOException | SAXException | TikaException e) {
            throw new RuntimeException(e);
//            throw new ApiException("Failed to extract MP3 metadata", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Преобразует строку с секундами (например, "215.0") в формат mm:ss.
     */
    private String formatDuration(String secondsStr) {
        if (secondsStr == null) {
            return "00:00";
        }
        try {
            double sec = Double.parseDouble(secondsStr);
            long totalSeconds = Math.round(sec);
            long minutes = totalSeconds / 60;
            long seconds = totalSeconds % 60;
            return String.format("%02d:%02d", minutes, seconds);
        } catch (NumberFormatException e) {
            return "00:00";
        }
    }
}

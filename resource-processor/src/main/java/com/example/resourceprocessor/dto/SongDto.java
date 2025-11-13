package com.example.resourceprocessor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * @author jabkevich
 */


@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SongDto {
    @NotNull(message = "ID is required")
    private Long id;

    @NotBlank(message = "Song name is required")
    @Size(max = 100)
    private String name;

    @NotBlank(message = "Song artist is required")
    @Size(max = 100)
    private String artist;

    @NotBlank(message = "Song album is required")
    @Size(max = 100)
    private String album;

    @Pattern(
            regexp = "^\\d{2}:[0-5]\\d$",
            message = "Duration must be in mm:ss format with seconds between 00 and 59"
    )
    private String duration;

    @Pattern(regexp = "^(19\\d{2}|20\\d{2})$", message = "Year must be between 1900 and 2099")
    private String year;

}

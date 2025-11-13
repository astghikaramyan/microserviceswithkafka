package com.example.song.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * @author jabkevich
 */

@Entity
@Table(name = "song")
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SongEntity {
    @Id
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String artist;

    @Column(nullable = false, length = 100)
    private String album;

    @Column(nullable = false, length = 5)
    private String duration;

    @Column(nullable = false, length = 4)
    private String year;

}


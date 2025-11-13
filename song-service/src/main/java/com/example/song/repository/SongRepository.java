package com.example.song.repository;

import com.example.song.entity.SongEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @author jabkevich
 */

@Repository
public interface SongRepository extends JpaRepository<SongEntity, Long> {
}
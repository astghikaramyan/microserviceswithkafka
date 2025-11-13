package com.example.storageservice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @author jabkevich
 */

@Repository
public interface StorageRepository extends JpaRepository<StorageEntity, Long> {
}

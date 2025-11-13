package com.example.resource.repository;

import com.example.resource.entity.ResourceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author jabkevich
 */
public interface ResourceRepository extends JpaRepository<ResourceEntity, Long> {
}

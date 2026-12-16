package com.example.luggar.location;

import com.example.luggar.common.exception.ResourceNotFoundException;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StorageLocationRepository extends JpaRepository<StorageLocation, Long> {

    List<StorageLocation> findByOwnerId(Long ownerId);
    boolean existsByOwnerId(Long ownerId);
    default StorageLocation findStorageLocationByIdOrThrow(Long id){
        return findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Storage location with id " +id + " not found."));
    }

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from StorageLocation l where l.id = :id")
    Optional<StorageLocation> findByIdForUpdate(@Param("id") Long id);

    default StorageLocation lockStorageLocationByIdOrThrow(Long id){
        return findByIdForUpdate(id).orElseThrow(
                () -> new ResourceNotFoundException("Storage location with id " +id + " not found."));
    }
}

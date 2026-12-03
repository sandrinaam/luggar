package com.example.luggar.location.services;

import com.example.luggar.common.Query;
import com.example.luggar.location.StorageLocationMapper;
import com.example.luggar.location.StorageLocationRepository;
import com.example.luggar.location.dto.StorageLocationResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetOwnerLocationService implements Query<Long, List<StorageLocationResponse>> {

    private final StorageLocationMapper storageLocationMapper;

    private final StorageLocationRepository storageLocationRepository;

    public GetOwnerLocationService(StorageLocationMapper storageLocationMapper, StorageLocationRepository storageLocationRepository) {
        this.storageLocationMapper = storageLocationMapper;
        this.storageLocationRepository = storageLocationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<List<StorageLocationResponse>> execute(Long userId){

        List<StorageLocationResponse> locations = storageLocationRepository.findByOwnerId(userId)
                .stream()
                .map(storageLocationMapper::toResponse)
                .toList();

        return ResponseEntity.ok(locations);
    }
}

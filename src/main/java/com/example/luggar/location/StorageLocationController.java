package com.example.luggar.location;

import com.example.luggar.location.dto.*;
import com.example.luggar.location.services.*;
import com.example.luggar.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class StorageLocationController {

    private final CreateStorageLocationService createStorageLocationService;

    private final DeleteStorageLocationService deleteStorageLocationService;

    private final GetOwnerLocationService getOwnerLocationService;

    private final GetStorageLocationByIdService getStorageLocationByIdService;

    private final GetStorageLocationsService getStorageLocationsService;

    private final UpdateStorageLocationService updateStorageLocationService;

    private final CurrentUser currentUser;

    private final GetAvailabilityService getAvailabilityService;

    public StorageLocationController(CreateStorageLocationService createStorageLocationService,
                                     DeleteStorageLocationService deleteStorageLocationService,
                                     GetOwnerLocationService getOwnerLocationService,
                                     GetStorageLocationByIdService getStorageLocationByIdService,
                                     GetStorageLocationsService getStorageLocationsService,
                                     UpdateStorageLocationService updateStorageLocationService,
                                     CurrentUser currentUser,
                                     GetAvailabilityService getAvailabilityService) {
        this.createStorageLocationService = createStorageLocationService;
        this.deleteStorageLocationService = deleteStorageLocationService;
        this.getOwnerLocationService = getOwnerLocationService;
        this.getStorageLocationByIdService = getStorageLocationByIdService;
        this.getStorageLocationsService = getStorageLocationsService;
        this.updateStorageLocationService = updateStorageLocationService;
        this.currentUser = currentUser;
        this.getAvailabilityService = getAvailabilityService;
    }

    @PostMapping("/location")
    public ResponseEntity<StorageLocationResponse> createStorageLocation(@Valid @RequestBody StorageLocationRequest request) {
        return createStorageLocationService.execute(new CreateStorageLocationCommand(currentUser.id(), request));
    }

    @GetMapping("/location")
    public ResponseEntity<List<StorageLocationResponse>> getLocations(){
        return getStorageLocationsService.execute(null);
    }

    @GetMapping("/location/{id}")
    public ResponseEntity<StorageLocationResponse> getLocationById(@PathVariable Long id){
        return getStorageLocationByIdService.execute(id);
    }

    @GetMapping("/location/my")
    public ResponseEntity<List<StorageLocationResponse>> getMyLocations() {
        return getOwnerLocationService.execute(currentUser.id());
    }

    @GetMapping("/location/{id}/availability")
    public ResponseEntity<AvailabilityResponse> getAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return getAvailabilityService.execute(id, from, to);
    }

    @PutMapping("/location/{id}")
    public ResponseEntity<StorageLocationResponse> updateStorageLocation(@PathVariable Long id, @Valid @RequestBody UpdateStorageLocationRequest request) {
        return updateStorageLocationService.execute(new UpdateStorageLocationCommand(currentUser.id(), id, request));
    }

    @DeleteMapping("/location/{id}")
    public ResponseEntity<Void> deleteStorageLocation(@PathVariable Long id) {
        return deleteStorageLocationService.execute(new DeleteStorageLocationCommand(currentUser.id(), id));
    }
}

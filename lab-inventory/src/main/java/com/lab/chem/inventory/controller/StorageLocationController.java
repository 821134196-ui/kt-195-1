package com.lab.chem.inventory.controller;

import com.lab.chem.common.domain.R;
import com.lab.chem.common.enums.TempZone;
import com.lab.chem.inventory.domain.StorageLocation;
import com.lab.chem.inventory.dto.StorageLocationRequest;
import com.lab.chem.inventory.repository.StorageLocationRepository;
import com.lab.chem.common.exception.BusinessException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/storage-locations")
@RequiredArgsConstructor
public class StorageLocationController {

    private final StorageLocationRepository locationRepository;

    @PostMapping
    public R<StorageLocation> create(@Valid @RequestBody StorageLocationRequest request) {
        StorageLocation location = new StorageLocation();
        location.setCode(request.getCode());
        location.setName(request.getName());
        location.setBuilding(request.getBuilding());
        location.setRoom(request.getRoom());
        location.setCabinet(request.getCabinet());
        location.setTempZone(request.getTempZone());
        location.setCapacity(request.getCapacity());
        location.setCurrentUsage(request.getCurrentUsage() != null ? request.getCurrentUsage() : java.math.BigDecimal.ZERO);
        location.setHazardLevelAllowed(request.getHazardLevelAllowed());
        return R.ok(locationRepository.save(location));
    }

    @PutMapping("/{id}")
    public R<StorageLocation> update(@PathVariable Long id, @Valid @RequestBody StorageLocationRequest request) {
        StorageLocation location = locationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("库位不存在: " + id));
        location.setCode(request.getCode());
        location.setName(request.getName());
        location.setBuilding(request.getBuilding());
        location.setRoom(request.getRoom());
        location.setCabinet(request.getCabinet());
        location.setTempZone(request.getTempZone());
        location.setCapacity(request.getCapacity());
        location.setHazardLevelAllowed(request.getHazardLevelAllowed());
        return R.ok(locationRepository.save(location));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        StorageLocation location = locationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("库位不存在: " + id));
        location.setDeleted(true);
        locationRepository.save(location);
        return R.ok();
    }

    @GetMapping("/{id}")
    public R<StorageLocation> getById(@PathVariable Long id) {
        StorageLocation location = locationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("库位不存在: " + id));
        return R.ok(location);
    }

    @GetMapping
    public R<List<StorageLocation>> listAll() {
        return R.ok(locationRepository.findAll());
    }

    @GetMapping("/by-temp-zone/{tempZone}")
    public R<List<StorageLocation>> getByTempZone(@PathVariable TempZone tempZone) {
        return R.ok(locationRepository.findByTempZone(tempZone));
    }
}

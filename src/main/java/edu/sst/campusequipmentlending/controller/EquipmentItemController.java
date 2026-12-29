package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPageResponse;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.service.EquipmentItemService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/listings")
public class EquipmentItemController {

    private final EquipmentItemService equipmentItemService;

    public EquipmentItemController(EquipmentItemService equipmentItemService) {
        this.equipmentItemService = equipmentItemService;
    }

    @PostMapping
    public ResponseEntity<EquipmentItemResponse> create(
            @Valid @RequestBody EquipmentItemCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipmentItemService.create(request));
    }

    @GetMapping
    public ResponseEntity<EquipmentItemPageResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be at least 0") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "size must be at least 1")
            @Max(value = 100, message = "size must not exceed 100") int size
    ) {
        return ResponseEntity.ok(equipmentItemService.findAll(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipmentItemResponse> findById(
            @PathVariable @Positive(message = "id must be a positive integer") Long id
    ) {
        return ResponseEntity.ok(equipmentItemService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipmentItemResponse> replace(
            @PathVariable @Positive(message = "id must be a positive integer") Long id,
            @Valid @RequestBody EquipmentItemReplaceRequest request
    ) {
        return ResponseEntity.ok(equipmentItemService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<EquipmentItemResponse> patch(
            @PathVariable @Positive(message = "id must be a positive integer") Long id,
            @Valid @RequestBody EquipmentItemPatchRequest request
    ) {
        return ResponseEntity.ok(equipmentItemService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<EquipmentItemPageResponse> searchByTag(
            @RequestParam @NotBlank(message = "tag must not be blank") String tag,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be at least 0") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "size must be at least 1")
            @Max(value = 100, message = "size must not exceed 100") int size
    ) {
        return ResponseEntity.ok(equipmentItemService.searchByTag(tag, page, size));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<EquipmentItemPageResponse> findByOwnerId(
            @PathVariable @Positive(message = "ownerId must be a positive integer") Long ownerId,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be at least 0") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "size must be at least 1")
            @Max(value = 100, message = "size must not exceed 100") int size
    ) {
        return ResponseEntity.ok(equipmentItemService.findByOwnerId(ownerId, page, size));
    }
}

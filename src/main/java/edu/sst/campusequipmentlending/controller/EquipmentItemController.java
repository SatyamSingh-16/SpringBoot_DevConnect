package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.service.EquipmentItemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class EquipmentItemController {

    private final EquipmentItemService equipmentItemService;

    public EquipmentItemController(EquipmentItemService equipmentItemService) {
        this.equipmentItemService = equipmentItemService;
    }

    @PostMapping
    public ResponseEntity<EquipmentItemResponse> create(
            @RequestBody EquipmentItemCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipmentItemService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<EquipmentItemResponse>> findAll() {
        return ResponseEntity.ok(equipmentItemService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipmentItemResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(equipmentItemService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipmentItemResponse> replace(
            @PathVariable Long id,
            @RequestBody EquipmentItemReplaceRequest request
    ) {
        return ResponseEntity.ok(equipmentItemService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<EquipmentItemResponse> patch(
            @PathVariable Long id,
            @RequestBody EquipmentItemPatchRequest request
    ) {
        return ResponseEntity.ok(equipmentItemService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<EquipmentItemResponse>> searchByTag(@RequestParam String tag) {
        return ResponseEntity.ok(equipmentItemService.searchByTag(tag));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<List<EquipmentItemResponse>> findByOwnerId(@PathVariable Long ownerId) {
        return ResponseEntity.ok(equipmentItemService.findByOwnerId(ownerId));
    }
}

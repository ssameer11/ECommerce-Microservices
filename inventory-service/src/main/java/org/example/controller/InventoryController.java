package org.example.controller;

import org.example.entity.Inventory;
import org.example.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/inventory")
public class InventoryController {
    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{productId}/availability")
    public ResponseEntity<Boolean> checkStock(
            @PathVariable Long productId,
            @RequestParam int quantity) {
        return ResponseEntity.ok(inventoryService.isStockAvailable(productId, quantity));
    }

    @PostMapping
    public ResponseEntity<Inventory> createInventory(@RequestBody Inventory inventory) {
        return ResponseEntity.ok(inventoryService.createInventory(inventory));
    }

    @PostMapping("/deduct")
    public ResponseEntity<String> deductStock(
            @RequestBody Map<Long, Integer> deductions) {
        try {
            inventoryService.deductStock(deductions);
            return ResponseEntity.ok("Stock deducted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
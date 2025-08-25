package org.example.clients;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "inventory-service")
public interface InventoryClient {
    @PostMapping("/inventory/deduct")
    ResponseEntity<String> deductStock(@RequestBody Map<Long, Integer> deductions);

    @GetMapping("/inventory/{productId}/availability")
    ResponseEntity<Boolean> checkStockAvailability(
            @PathVariable Long productId,
            @RequestParam int quantity);
}

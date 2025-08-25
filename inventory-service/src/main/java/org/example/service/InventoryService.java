package org.example.service;

import org.example.entity.Inventory;
import org.example.repository.InventoryRepository;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.Map;
import java.util.Optional;

@Service
public class InventoryService {
    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public boolean isStockAvailable(Long productId, int quantity) {
        Optional<Inventory> inventory = inventoryRepository.findById(productId);
        return inventory.map(i -> i.getStock() >= quantity).orElse(false);
    }

    public Inventory createInventory(Inventory inventory) {
        return inventoryRepository.save(inventory);
    }

    @Transactional
    public void deductStock(Map<Long, Integer> deductions) {
        for (Map.Entry<Long, Integer> entry : deductions.entrySet()) {
            Long productId = entry.getKey();
            int quantity = entry.getValue();

            Inventory inventory = inventoryRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            if (inventory.getStock() < quantity) {
                throw new RuntimeException("Insufficient stock for product: " + productId);
            }

            inventory.setStock(inventory.getStock() - quantity);
            inventoryRepository.save(inventory);
        }
    }
}

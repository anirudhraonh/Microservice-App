package com.prgrammingtechie.inventory_service.service;

import com.prgrammingtechie.inventory_service.dto.InventoryResponse;
import com.prgrammingtechie.inventory_service.model.Inventory;
import com.prgrammingtechie.inventory_service.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public List<InventoryResponse> isInStock(List<String> skuCodeList){
        return inventoryRepository.findBySkuCodeIn(skuCodeList).stream()
                .map(this::convertToInventoryResponse)
                .toList();
    }

    //HELPER METHOD
    private InventoryResponse convertToInventoryResponse(Inventory inventory) {
        return InventoryResponse.builder()
                .skuCode(inventory.getSkuCode())
                .inStock(inventory.getQuantity() > 0)
                .build();
    }
}

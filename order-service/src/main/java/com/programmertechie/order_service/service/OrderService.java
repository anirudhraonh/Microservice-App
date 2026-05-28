package com.programmertechie.order_service.service;

import com.programmertechie.order_service.dto.InventoryResponse;
import com.programmertechie.order_service.dto.OrderLineItemsDto;
import com.programmertechie.order_service.dto.OrderRequest;
import com.programmertechie.order_service.model.Order;
import com.programmertechie.order_service.model.OrderLineItems;
import com.programmertechie.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final WebClient webClient;

    public String placeOrder(OrderRequest orderRequest){
        Order order = new Order();
        order.setOrderNumber(UUID.randomUUID().toString());

        List<OrderLineItems> orderLineItems = orderRequest.getOrderLineItemsDtoList()
                .stream()
                .map(this::mapToOrderLineItem)
                .toList();
        order.setOrderLineItems(orderLineItems);

        List<String> skuCodeList = order.getOrderLineItems().stream()
                .map(OrderLineItems::getSkuCode)
                .toList();

        //CHECK INVENTORY
//        Boolean result = webClient.get()
//                .uri("http://localhost:8082/api/inventory")
//                .retrieve()
//                .bodyToMono(Boolean.class)
//                .block();           //Synchronous req

        List<com.programmertechie.order_service.dto.InventoryResponse> inventoryResponses = webClient.post()
                .uri("http://inventory-service/api/inventory")
                .bodyValue(skuCodeList)
                .retrieve()
                .bodyToFlux(InventoryResponse.class)
                .collectList()
                .block();

        assert inventoryResponses != null;
        if (inventoryResponses.isEmpty()) throw new RuntimeException("Could not fetch inventory");

        List<String> itemsNotInStock = inventoryResponses.stream()
                .filter(inventoryResponse -> !inventoryResponse.isInStock())
                .map(InventoryResponse::getSkuCode)
                .toList();

        //place order IF product is in stock
        if (!itemsNotInStock.isEmpty()) {
            return "Items " + itemsNotInStock + " not in stock";
        }
        else{
            orderRepository.save(order);
            return "Order placed successfully.";
        }
    }

    private OrderLineItems mapToOrderLineItem(OrderLineItemsDto orderLineItemsDto) {
        OrderLineItems orderLineItems = new OrderLineItems();
        orderLineItems.setPrice(orderLineItemsDto.getPrice());
        orderLineItems.setQuantity(orderLineItemsDto.getQuantity());
        orderLineItems.setSkuCode(orderLineItemsDto.getSkuCode());

        return orderLineItems;
    }
}

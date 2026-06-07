package org.example.it211_session20_bai3.service;

import lombok.RequiredArgsConstructor;
import org.example.it211_session20_bai3.model.dto.OrderSummaryDTO;
import org.example.it211_session20_bai3.model.entity.AppUser;
import org.example.it211_session20_bai3.model.entity.OrderStatus;
import org.example.it211_session20_bai3.model.entity.PurchaseOrder;
import org.example.it211_session20_bai3.repository.AppUserRepository;
import org.example.it211_session20_bai3.repository.PurchaseOrderRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final PurchaseOrderRepository orderRepository;
    private final AppUserRepository userRepository;

    public OrderSummaryDTO getMySummary() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<PurchaseOrder> allOrders = orderRepository.findAllByUser(user);

        List<PurchaseOrder> completedOrders = allOrders.stream()
                .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
                .collect(Collectors.toList());

        double totalSpent = completedOrders.stream()
                .flatMap(order -> order.getOrderItems().stream())
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();

        List<String> purchasedItems = completedOrders.stream()
                .flatMap(order -> order.getOrderItems().stream())
                .map(item -> item.getProduct().getName())
                .distinct()
                .collect(Collectors.toList());

        return new OrderSummaryDTO(totalSpent, purchasedItems);
    }
}
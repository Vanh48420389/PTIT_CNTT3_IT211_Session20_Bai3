package org.example.it211_session20_bai3.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class OrderSummaryDTO {
    private double totalSpent;
    private List<String> purchasedItems;
}
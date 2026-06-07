package org.example.it211_session20_bai3.repository;

import org.example.it211_session20_bai3.model.entity.AppUser;
import org.example.it211_session20_bai3.model.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    List<PurchaseOrder> findAllByUser(AppUser user);
}
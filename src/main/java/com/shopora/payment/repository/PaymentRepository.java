package com.shopora.payment.repository;

import com.shopora.payment.model.Payment;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, String> {
  Optional<Payment> findByOrderId(String orderId);
}

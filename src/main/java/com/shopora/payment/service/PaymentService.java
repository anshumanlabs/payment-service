package com.shopora.payment.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shopora.payment.dto.PaymentRequest;
import com.shopora.payment.dto.PaymentResponse;
import com.shopora.payment.exception.PaymentNotFoundException;
import com.shopora.payment.model.Payment;
import com.shopora.payment.repository.PaymentRepository;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {
        Payment payment = new Payment(request.orderId(), request.amount(), request.currency());
        payment.setProvider(request.provider() == null ? "MOCK_GATEWAY" : request.provider());
        Payment saved = paymentRepository.save(payment);

        scheduleCompletion(saved.getId());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(String id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException(id));
        return toResponse(payment);
    }

    public PaymentResponse getPaymentByOrder(String orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new PaymentNotFoundException("order:" + orderId));
        return toResponse(payment);
    }

    @Transactional
    public PaymentResponse updateStatus(String id, String status) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException(id));
        payment.setStatus(status);
        payment.setUpdatedAt(LocalDateTime.now());
        Payment saved = paymentRepository.save(payment);
        return toResponse(saved);
    }

    private void scheduleCompletion(String paymentId) {
        new Thread(() -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            updateStatus(paymentId, "SUCCESS");
        }).start();
    }

    @Scheduled(fixedDelayString = "${app.payment.poll-interval-ms:5000}")
    @Transactional
    public void retryPendingPayments() {
        List<Payment> pending = paymentRepository.findAll().stream()
                .filter(p -> "PENDING".equals(p.getStatus()))
                .collect(Collectors.toList());
        for (Payment p : pending) {
            updateStatus(p.getId(), "SUCCESS");
        }
    }

    private PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(
                p.getId(), p.getOrderId(), p.getStatus(), p.getProvider(),
                p.getAmount(), p.getCurrency(),
                p.getCreatedAt() == null ? null : p.getCreatedAt().toString(),
                p.getUpdatedAt() == null ? null : p.getUpdatedAt().toString(),
                "Mock sandbox payment. Do not use real cards."
        );
    }
}

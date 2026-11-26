package com.shopora.payment.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.shopora.payment.dto.PaymentRequest;
import com.shopora.payment.dto.PaymentResponse;
import com.shopora.payment.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse create(@Valid @RequestBody PaymentRequest request) {
        return paymentService.createPayment(request);
    }

    @GetMapping("/{id}")
    public PaymentResponse status(@PathVariable String id) {
        return paymentService.getPayment(id);
    }

    @GetMapping
    public PaymentResponse byOrder(@RequestParam String orderId) {
        return paymentService.getPaymentByOrder(orderId);
    }

    @PatchMapping("/{id}/status")
    public PaymentResponse updateStatus(@PathVariable String id, @RequestParam String status) {
        return paymentService.updateStatus(id, status);
    }
}

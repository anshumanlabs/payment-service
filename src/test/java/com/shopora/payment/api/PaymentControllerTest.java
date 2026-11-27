package com.shopora.payment;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopora.payment.api.PaymentController;
import com.shopora.payment.dto.PaymentRequest;
import com.shopora.payment.dto.PaymentResponse;
import com.shopora.payment.service.PaymentService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockBean private PaymentService paymentService;

  private PaymentRequest request() {
    return new PaymentRequest("ord-1", new BigDecimal("100.00"), "INR", "tok_123", "MOCK_GATEWAY");
  }

  @Test
  void createPaymentReturnsCreated() throws Exception {
    PaymentResponse response =
        new PaymentResponse(
            "pay-1",
            "ord-1",
            "PENDING",
            "MOCK_GATEWAY",
            new BigDecimal("100.00"),
            "INR",
            "2026-01-01T00:00:00",
            null,
            "Mock sandbox payment. Do not use real cards.");
    org.mockito.Mockito.when(paymentService.createPayment(org.mockito.ArgumentMatchers.any()))
        .thenReturn(response);

    mockMvc
        .perform(
            post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request())))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.paymentId").value("pay-1"))
        .andExpect(jsonPath("$.status").value("PENDING"));
  }

  @Test
  void getPaymentStatusReturnsOk() throws Exception {
    PaymentResponse response =
        new PaymentResponse(
            "pay-1",
            "ord-1",
            "SUCCESS",
            "MOCK_GATEWAY",
            new BigDecimal("100.00"),
            "INR",
            "2026-01-01T00:00:00",
            "2026-01-01T00:00:05",
            "Mock sandbox payment. Do not use real cards.");
    org.mockito.Mockito.when(paymentService.getPayment("pay-1")).thenReturn(response);

    mockMvc
        .perform(get("/api/payments/pay-1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("SUCCESS"));
  }
}

package com.shopora.payment.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.shopora.payment.dto.PaymentRequest;
import com.shopora.payment.dto.PaymentResponse;
import com.shopora.payment.service.PaymentService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private PaymentService paymentService;

  private PaymentRequest request() {
    return new PaymentRequest("ord-1", new BigDecimal("100.00"), "INR", "tok_123", "MOCK_GATEWAY");
  }

  private PaymentResponse response(String status) {
    return new PaymentResponse(
        "pay-1",
        "ord-1",
        status,
        "MOCK_GATEWAY",
        new BigDecimal("100.00"),
        "INR",
        "2026-01-01T00:00:00",
        status.equals("SUCCESS") ? "2026-01-01T00:00:05" : null,
        "Mock sandbox payment. Do not use real cards.");
  }

  @Test
  void createPaymentReturnsCreated() throws Exception {

    when(paymentService.createPayment(any())).thenReturn(response("PENDING"));

    mockMvc
        .perform(
            post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request())))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.paymentId").value("pay-1"))
        .andExpect(jsonPath("$.status").value("PENDING"))
        .andExpect(jsonPath("$.currency").value("INR"));
  }

  @Test
  void getPaymentStatusReturnsOk() throws Exception {

    when(paymentService.getPayment("pay-1")).thenReturn(response("SUCCESS"));

    mockMvc
        .perform(get("/api/payments/pay-1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.paymentId").value("pay-1"))
        .andExpect(jsonPath("$.status").value("SUCCESS"));
  }
}

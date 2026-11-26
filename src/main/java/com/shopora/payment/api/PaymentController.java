package com.shopora.payment.api;
import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*; import java.math.BigDecimal; import java.util.*;
@RestController @RequestMapping("/api/payments") public class PaymentController {
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public PaymentResponse create(@Valid @RequestBody PaymentRequest req){return new PaymentResponse(UUID.randomUUID().toString(),req.orderId(),"PENDING","MOCK_GATEWAY","Sandbox placeholder only: integrate gateway token and verified callback/webhook.");}
 @GetMapping("/{paymentId}") public Map<String,String> status(@PathVariable String paymentId){return Map.of("paymentId",paymentId,"status","NOT_IMPLEMENTED","message","Add payment persistence and gateway status lookup.");}
 public record PaymentRequest(@NotBlank String orderId,@NotNull @DecimalMin("0.01") BigDecimal amount,@NotBlank String currency,@NotBlank String paymentMethodToken){}
 public record PaymentResponse(String paymentId,String orderId,String status,String provider,String message){}
}

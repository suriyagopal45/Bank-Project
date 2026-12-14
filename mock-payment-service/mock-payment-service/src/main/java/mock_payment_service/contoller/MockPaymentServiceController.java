package mock_payment_service.contoller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mock_payment_service.dto.request.MockCreatePaymentRequest;
import mock_payment_service.dto.request.MockWebHookRequest;
import mock_payment_service.dto.response.MockPaymentOrderResponse;
import mock_payment_service.service.MockPaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/mock-payments")
@RequiredArgsConstructor
public class MockPaymentServiceController {

    private final MockPaymentService mockPaymentService;

    @PostMapping("/create-order")
    public ResponseEntity<MockPaymentOrderResponse> createOrder(
            @Valid @RequestBody MockCreatePaymentRequest request){

        return ResponseEntity.status(HttpStatus.CREATED).body(mockPaymentService.createOrder(request));
    }


    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebHook(
            @RequestBody MockWebHookRequest mockWebHookRequest
    )
    {
        mockPaymentService.handleWebHook(mockWebHookRequest);
        return  ResponseEntity.status(HttpStatus.OK).body("WebHook handled successfully");
    }
}

package mock_payment_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MockWebHookRequest {

    @NotBlank(message = "Event is needed")
    String event;

    @NotNull(message = "Payment ID is required")
    private Long paymentId;
}

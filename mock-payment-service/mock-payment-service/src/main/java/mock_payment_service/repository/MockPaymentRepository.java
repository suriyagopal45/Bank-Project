package mock_payment_service.repository;


import mock_payment_service.entity.MockPayment;
import mock_payment_service.messaging.events.PaymentFailureEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MockPaymentRepository extends JpaRepository<MockPayment, Long> {
}

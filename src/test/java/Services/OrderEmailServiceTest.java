package Services;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import Domain.Order;
import Domain.Restaurant;
import Domain.Role;
import Domain.User;
import Persistence.UserRepository;

class OrderEmailServiceTest {

    @Test
    void testOrderPlacedEmail() {
        UserRepository users = new UserRepository();
        users.addUser(new User("isra", "123456", Role.CUSTOMER, "customer@example.com"));
        EmailService sender = mock(EmailService.class);
        Order order = mock(Order.class);
        when(order.getCustomerName()).thenReturn("isra");
        when(order.getId()).thenReturn(12);
        when(order.getRestaurant()).thenReturn(new Restaurant(1, "Trio", true, 32, 35));

        new OrderEmailService(users, sender).orderPlaced(order);

        verify(sender).sendEmail(eq("customer@example.com"), contains("#12"), contains("received your order #12"));
    }

    @Test
    void testOutForDeliveryEmail() {
        UserRepository users = new UserRepository();
        users.addUser(new User("isra", "123456", Role.CUSTOMER, "customer@example.com"));
        EmailService sender = mock(EmailService.class);
        Order order = mock(Order.class);
        when(order.getCustomerName()).thenReturn("isra");
        when(order.getId()).thenReturn(12);
        when(order.getRestaurant()).thenReturn(new Restaurant(1, "Trio", true, 32, 35));

        new OrderEmailService(users, sender).outForDelivery(order);

        verify(sender).sendEmail(eq("customer@example.com"), contains("out for delivery"), contains("out for delivery"));
    }
}

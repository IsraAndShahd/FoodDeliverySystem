package Services;

import Domain.Order;
import Domain.User;
import Persistence.UserRepository;

public class OrderEmailService {
    private final UserRepository users;
    private final EmailService emailService;
    
    /**
     * sends emails to the users when an order is made and when an order is out for delivery 
     * @param users the repository used to retrieve customer information
     * @param emailService the service responsible for sending emails
     */

    public OrderEmailService(UserRepository users, EmailService emailService) {
        this.users = users;
        this.emailService = emailService;
    }

    public void orderPlaced(Order order) {
        send(order, "Violet - Order #" + order.getId() + " received",
                "Hello " + order.getCustomerName() + ",\n\n" +
                order.getRestaurant().getName() + " has received your order #" + order.getId() + "." +
                "\n\nThank you for ordering with Violet!");
    }

    public void outForDelivery(Order order) {
        send(order, "Violet - Order #" + order.getId() + " out for delivery",
                "Hello " + order.getCustomerName() + ",\n\n" +
                "Your order #" + order.getId() + " from " + order.getRestaurant().getName() +
                " is out for delivery!\n\nThank you for ordering with Violet!");
    }

    private void send(Order order, String subject, String body) {
        User customer = users.findByUsername(order.getCustomerName());
        if (customer == null || customer.getEmail().isEmpty()) return;
        emailService.sendEmail(customer.getEmail(), subject, body);
    }
}

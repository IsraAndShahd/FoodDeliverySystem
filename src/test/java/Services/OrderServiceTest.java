package Services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import Domain.ExpressOrder;
import Domain.MenuItem;
import Domain.Order;
import Domain.OrderItem;
import Domain.Restaurant;
import Domain.ScheduledOrder;
import Domain.StandardOrder;
import Persistence.OrderRepository;
import Strategy.PricingStrategy;

class OrderServiceTest {

    @Test
    void testNullOrderRepository() {
        PricingService pricingService = mock(PricingService.class);
        assertThrows(IllegalArgumentException.class, () -> {
            new OrderService(null, pricingService);
        });
    }

    @Test
    void testNullPricingService() {
        OrderRepository orderrepo = mock(OrderRepository.class);
        assertThrows(IllegalArgumentException.class, () -> {
            new OrderService(orderrepo, null);
        });
    }

    @Test
    void testCreateStandardOrder() {
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 2));

        OrderRepository orderrepo = mock(OrderRepository.class);
        PricingService pricingService = mock(PricingService.class);
        OrderService service = new OrderService(orderrepo, pricingService);

        when(orderrepo.nextId()).thenReturn(1);

        Order order = service.createStandardOrder("Isra", restaurant, orderItems, 5.7);

        assertInstanceOf(StandardOrder.class, order);
        assertEquals(1, order.getId());
        assertEquals("Isra", order.getCustomerName());
        assertEquals(2, order.getItemCount());
        assertEquals(5.7, order.getDeliveryDistanceKm());
        verify(orderrepo).nextId();
        verify(orderrepo).add(order);
    }

    @Test
    void testCreateStandardOrderWithAddress() {
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 2));

        OrderRepository orderrepo = mock(OrderRepository.class);
        PricingService pricingService = mock(PricingService.class);
        OrderService service = new OrderService(orderrepo, pricingService);

        when(orderrepo.nextId()).thenReturn(2);

        Order order = service.createStandardOrderWithAddress("Isra", restaurant, orderItems, "  Nablus  ");

        assertInstanceOf(StandardOrder.class, order);
        assertEquals(2, order.getId());
        assertEquals(0.0, order.getDeliveryDistanceKm());
        assertEquals("Nablus", order.getDeliveryAddress());
        verify(orderrepo).add(order);
    }


    @Test
    void testCreateExpressOrder() {
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 2));

        OrderRepository orderrepo = mock(OrderRepository.class);
        OrderService service = new OrderService(orderrepo, mock(PricingService.class));

        when(orderrepo.nextId()).thenReturn(3);

        Order order = service.createExpressOrder("Isra", restaurant, orderItems, 5.7, 10.0);

        assertInstanceOf(ExpressOrder.class, order);
        assertEquals(3, order.getId());
        assertEquals(10.0, ((ExpressOrder) order).getAdditionalDeliveryFee());
        verify(orderrepo).add(order);
    }


    @Test
    void testCreateScheduledOrder() {
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 2));

        OrderRepository orderrepo = mock(OrderRepository.class);
        OrderService service = new OrderService(orderrepo, mock(PricingService.class));
        LocalDateTime deliveryTime = LocalDateTime.now().plusDays(2);

        when(orderrepo.nextId()).thenReturn(4);

        Order order = service.createScheduledOrder("Isra", restaurant, orderItems, 5.7, deliveryTime);

        assertInstanceOf(ScheduledOrder.class, order);
        assertEquals(4, order.getId());
        assertEquals(deliveryTime, ((ScheduledOrder) order).getScheduledDeliveryTime());
        verify(orderrepo).add(order);
    }


    @Test
    void testFindOrderById() {
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 2));

        OrderRepository orderrepo = mock(OrderRepository.class);
        OrderService service = new OrderService(orderrepo, mock(PricingService.class));
        Order order = new StandardOrder(1, "Isra", restaurant, orderItems, 5.7);

        when(orderrepo.findById(1)).thenReturn(order);

        assertSame(order, service.findOrderById(1));
        verify(orderrepo).findById(1);
    }

    @Test
    void testOrderNotFound() {
        OrderRepository orderrepo = mock(OrderRepository.class);
        OrderService service = new OrderService(orderrepo, mock(PricingService.class));

        when(orderrepo.findById(10)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> {
            service.findOrderById(10);
        });

        verify(orderrepo).findById(10);
    }


    @Test
    void testCalculateOrderTotal() {
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 2));

        OrderRepository orderrepo = mock(OrderRepository.class);
        PricingService pricingService = mock(PricingService.class);
        OrderService service = new OrderService(orderrepo, pricingService);
        PricingStrategy strategy = mock(PricingStrategy.class);
        Order order = new StandardOrder(1, "Isra", restaurant, orderItems, 5.7);

        when(orderrepo.findById(1)).thenReturn(order);
        when(pricingService.calculateFinalBill(order, 50.0, strategy)).thenReturn(57.0);

        assertEquals(57.0, service.calculateOrderTotal(1, strategy));
        verify(orderrepo).findById(1);
        verify(pricingService).calculateFinalBill(order, 50.0, strategy);
    }

    @Test
    void testCalculateOrderTotalForMissingOrder() {
        OrderRepository orderrepo = mock(OrderRepository.class);
        PricingService pricingService = mock(PricingService.class);
        OrderService service = new OrderService(orderrepo, pricingService);
        PricingStrategy strategy = mock(PricingStrategy.class);

        assertThrows(IllegalArgumentException.class, () -> {
            service.calculateOrderTotal(10, strategy);
        });

        verifyNoInteractions(pricingService);
    }
}

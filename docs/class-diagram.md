# UML class diagram

The diagram includes the presentation, application, domain, and persistence
classes. Interface realizations show the Strategy and Observer patterns.

```mermaid
classDiagram
    class Main {
        +main(args: String[]) void
    }
    class ConsoleApplication {
        -AuthService auth
        -RestaurantService restaurants
        -MenuService menus
        -OrderService orders
        -List drivers
        +run() void
    }
    class User {
        -int id
        -String email
        -String password
        -String role
        +getEmail() String
    }
    class Restaurant {
        -int id
        -String address
        -boolean isOpen
        -double deliveryRadiusKm
        -double minimumOrderValue
        +isOpen() boolean
    }
    class Menu {
        -int restaurantId
        -double price
        -boolean available
        +isAvailable() boolean
    }
    class DeliveryAddress {
        -String city
        -String street
        -double distanceKm
        +getDistanceKm() double
    }
    class OrderRequestItem {
        -int menuItemId
        -int quantity
    }
    class OrderItem {
        -int menuItemId
        -int quantity
        -double unitPrice
        +getSubtotal() double
    }
    class Order {
        -int id
        -int customerId
        -OrderStatus status
        -double subtotal
        -double deliveryFee
        -double totalPrice
        -PaymentStatus paymentStatus
        +addItem(item: OrderItem) void
        +transitionTo(next: OrderStatus) void
        +assignDriver(driver: Driver) void
        +recordPayment(accepted: boolean) void
    }
    class Driver {
        -int id
        -DriverType type
        -boolean available
        -double remainingRangeKm
        +isEligible(order: Order) boolean
        +markBusy() void
        +release() void
    }
    class OrderStatus {
        <<enumeration>>
        PENDING
        CONFIRMED
        PREPARING
        READY
        OUT_FOR_DELIVERY
        DELIVERED
        CANCELLED
    }
    class OrderType {
        <<enumeration>>
        STANDARD
        EXPRESS
        SCHEDULED
    }
    class DriverType {
        <<enumeration>>
        BICYCLE
        MOTORCYCLE
        CAR
        ELECTRIC_VEHICLE
    }
    class PaymentStatus {
        <<enumeration>>
        UNPAID
        REJECTED
        PAID
    }
    class InMemoryRepository {
        -Map entries
        +add(id: int, item: T) void
        +get(id: int) T
        +all() List
    }
    class AuthService {
        +register(user: User) void
        +login(email: String, password: String) User
    }
    class RestaurantService {
        +addRestaurant(restaurant: Restaurant) void
        +getOpenRestaurants() ArrayList
    }
    class MenuService {
        +addMenuItem(item: Menu) void
        +getAvailableMenuItems(restaurantId: int) ArrayList
    }
    class OrderService {
        +placeOrder(customerId: int, restaurantId: int, items: List, address: DeliveryAddress, type: OrderType, scheduledFor: LocalDateTime) Order
        +cancelOrder(orderId: int) boolean
        +updateOrderStatus(orderId: int, status: String) boolean
        +assignDriver(orderId: int, drivers: List, strategy: DriverSelectionStrategy) Driver
        +processCashPayment(orderId: int, amount: double) boolean
        +addObserver(observer: OrderObserver) void
    }
    class DriverSelectionStrategy {
        <<interface>>
        +ranking() Comparator
        +select(drivers: List, order: Order) Driver
    }
    class NearestDriverStrategy
    class FastestDriverStrategy
    class PricingStrategy {
        <<interface>>
        +price(subtotal: double) double
    }
    class NormalPricingStrategy
    class PeakHourPricingStrategy
    class PromotionalPricingStrategy
    class DiscountStrategy {
        <<interface>>
        +discount(pricedFood: double) double
    }
    class NoDiscountStrategy
    class PercentageDiscountStrategy
    class DeliveryFeeStrategy {
        <<interface>>
        +fee(distanceKm: double, type: OrderType) double
    }
    class DistanceDeliveryFeeStrategy
    class PaymentGateway {
        <<interface>>
        +processCash(order: Order, amount: double) boolean
    }
    class CashPaymentGateway
    class OrderObserver {
        <<interface>>
        +onStatusChanged(order: Order, status: OrderStatus) void
        +onDriverAssigned(order: Order, driver: Driver) void
    }
    class NotificationGateway {
        <<interface>>
        +sendToCustomer(customerId: int, message: String) void
    }
    class RestaurantNotificationGateway {
        <<interface>>
        +sendToRestaurant(restaurantId: int, message: String) void
    }
    class DriverNotificationGateway {
        <<interface>>
        +sendToDriver(driverId: int, message: String) void
    }
    class CustomerNotificationObserver
    class RestaurantNotificationObserver
    class DriverNotificationObserver

    Main --> ConsoleApplication
    ConsoleApplication --> AuthService
    ConsoleApplication --> RestaurantService
    ConsoleApplication --> MenuService
    ConsoleApplication --> OrderService
    ConsoleApplication o-- Driver
    AuthService --> InMemoryRepository
    RestaurantService --> InMemoryRepository
    MenuService --> InMemoryRepository
    OrderService --> InMemoryRepository
    OrderService --> RestaurantService
    OrderService --> MenuService
    OrderService --> DriverSelectionStrategy
    OrderService --> PricingStrategy
    OrderService --> DiscountStrategy
    OrderService --> DeliveryFeeStrategy
    OrderService --> PaymentGateway
    OrderService o-- OrderObserver
    InMemoryRepository o-- User
    InMemoryRepository o-- Restaurant
    InMemoryRepository o-- Menu
    InMemoryRepository o-- Order
    Restaurant "1" o-- "many" Menu
    Order "1" *-- "many" OrderItem
    Order --> DeliveryAddress
    Order --> OrderType
    Order --> OrderStatus
    Order --> PaymentStatus
    Order --> Driver
    OrderRequestItem --> Menu
    Driver --> DriverType
    NearestDriverStrategy ..|> DriverSelectionStrategy
    FastestDriverStrategy ..|> DriverSelectionStrategy
    NormalPricingStrategy ..|> PricingStrategy
    PeakHourPricingStrategy ..|> PricingStrategy
    PromotionalPricingStrategy ..|> PricingStrategy
    NoDiscountStrategy ..|> DiscountStrategy
    PercentageDiscountStrategy ..|> DiscountStrategy
    DistanceDeliveryFeeStrategy ..|> DeliveryFeeStrategy
    CashPaymentGateway ..|> PaymentGateway
    CustomerNotificationObserver ..|> OrderObserver
    RestaurantNotificationObserver ..|> OrderObserver
    DriverNotificationObserver ..|> OrderObserver
    CustomerNotificationObserver --> NotificationGateway
    RestaurantNotificationObserver --> RestaurantNotificationGateway
    DriverNotificationObserver --> DriverNotificationGateway
```

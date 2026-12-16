# Smart Food Delivery Management System 🛵

## 📑 Project Overview

We built this Java Swing desktop application for our Software Engineering course at An-Najah National University. Customers can choose a restaurant, place an order and follow it until delivery. Managers use a separate dashboard to update menus, manage orders and assign drivers.

---

## ✨ Main Features

### Restaurants and Menus

- Browse open restaurants and view available dishes with their prices and photos.
- Add or update restaurants and menu items from the manager dashboard.
- Change item availability when a dish sells out.

### Customer Orders

- Create a customer account and sign in.
- Choose items and quantities, then select a delivery location on the map.
- Place a standard order, request express delivery or schedule a delivery for later.
- Review the total, pay in cash and track the order under **My Orders**.

### Order Management

Managers update the order as the restaurant prepares it and the driver delivers it.

**Pending → Confirmed → Preparing → Ready → Out for Delivery → Delivered**

Customers can cancel a pending order. With email configured, they also receive a confirmation when they place an order and an update when it goes out for delivery.

### Drivers and Pricing

- Choose the nearest or fastest eligible driver.
- Check delivery distance, order size or battery range according to the vehicle type.
- Calculate totals using normal, peak-hour, express or promotional pricing.

---

## ⚖️ Business Rules

- An order must contain at least one available item. Each quantity must be positive.
- Scheduled deliveries require a future date and time. Express orders carry an extra fee.
- The delivery zone extends up to 25 km. For distance-based delivery, the base fee is 2 plus 0.50 per kilometre. A 6 km trip costs 5 before any express surcharge.
- Assigning an order makes the driver busy. Completing the delivery makes the driver available again.
- An order cannot skip a preparation step or change status after delivery.

---

## 🛠️ Technologies Used

- **Desktop application** — Java, Swing, FlatLaf and Ikonli
- **Email** — Jakarta Mail and dotenv-java
- **Build and testing** — Maven, JUnit 5, Mockito and JaCoCo
- **Code analysis** — GitHub Actions and SonarQube Cloud

## 📂 Project Structure

```text
FoodDeliverySystem/
├── src/
│   ├── main/java/
│   │   ├── Domain/          Orders, drivers, restaurants and payments
│   │   ├── Notification/    Observers for customers, restaurants and drivers
│   │   ├── Persistence/     Repositories and file operations
│   │   ├── Presentation/    Login, menus and dashboard screens
│   │   ├── Services/        Order processing, delivery and email
│   │   └── Strategy/        Pricing and driver selection
│   └── test/java/           Unit tests
├── data/                    Local records and images
├── docs/                    Project report and Javadoc
└── pom.xml                  Maven configuration
```

## 🗄️ Data Storage

The application reads and writes local files in `data/`. No database server is required.

| File or folder | Contents |
| --- | --- |
| `restaurants.txt` | Restaurant details and opening status |
| `menu.txt` | Menu items, prices and availability |
| `orders.txt` | Saved orders and their status |
| `drivers.txt` | Driver records |
| `users.txt` | Registered customer accounts |
| `images/` | Restaurant and menu item photos |

---

## 🚀 Installation and Setup

### Requirements

Use JDK 17, Apache Maven and either IntelliJ IDEA or Eclipse.

### Running the Project

```bash
git clone https://github.com/IsraAndShahd/FoodDeliverySystem.git
cd FoodDeliverySystem
mvn clean verify
```

1. Open `pom.xml` in IntelliJ IDEA or import the folder as an existing Maven project in Eclipse.
2. Set the project SDK to JDK 17 and let Maven load the dependencies.
3. Run [UserLogin.java](src/main/java/Presentation/UserLogin.java) with the project root as the working directory so the application can find `data/`.
4. Register a customer account, sign in and open a restaurant to try your first order.

### Email Setup

For order emails, copy [`.env.example`](.env.example) to `.env` beside `pom.xml`. Set `EMAIL_USERNAME` to the sender’s Gmail address and `EMAIL_PASSWORD` to a Gmail app password. Restart the application after saving the file.

---

## 🧪 Testing

We use JUnit 5 to test order status changes, delivery fees, pricing strategies and driver selection. Mockito lets us test notifications and payments, and control the clock when checking scheduled orders.

- Run `mvn test` to execute the tests.
- Run `mvn clean verify` and open `target/site/jacoco/index.html` to view coverage.

The Phase 2 run passed all **197 tests**. JaCoCo measured **89.8% line coverage** and SonarQube Cloud reported **85.5% overall coverage**. Both measurements exclude the Swing screens in `Presentation`.

[Project report and UML diagram](docs/Report.pdf) · [Javadoc](docs/javadoc-new/) · [GitHub Actions](https://github.com/IsraAndShahd/FoodDeliverySystem/actions) · [SonarQube Cloud](https://sonarcloud.io/dashboard?id=IsraAndShahd_FoodDeliverySystem)

---

## 🔒 Security

Use demo accounts and sample data when trying the application. Keep your `.env` file private and avoid using a password you use elsewhere.

## 🔮 Future Improvements

- Let customers save favourite restaurants and reorder a previous meal.
- Show the driver’s location on the map during delivery.
- Add online payment options alongside cash.

---

## 🎓 Academic Information & Authors

**Developed by** Isra Dweikat and Shahd Shade  
**Supervised by** Dr. Haya Samaana  
**Course** Software Engineering (10636313)  
**University** An-Najah National University  
**Semester** First semester, 2026–2027

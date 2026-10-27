# Smart Food Delivery Management System

Java 8 compatible, in-memory implementation of a food delivery workflow. The
`app.Main` class runs a small end-to-end demonstration of login, catalog browsing,
order placement, driver assignment, cash payment, and delivery notifications.

## Build and run

Use Maven 3.8 or newer and a JDK 8 or newer. CI uses JDK 21 while compiling the
application for Java 8.

```sh
mvn verify
java -cp target/classes app.Main
```

On macOS or Linux, `./scripts/test.sh` runs both commands. On Windows, run the
two commands above in a terminal with Maven and a JDK on the PATH.

The JaCoCo HTML report is generated at `target/site/jacoco/index.html` by
`mvn verify`. JUnit 5 tests cover valid and invalid order flows, pricing,
driver selection, order states, and type-specific rules. Mockito tests verify
notifications, payment, and clock interactions.

## Project layout

- `src/main/java/app`: presentation/demo entry point
- `src/main/java/service`: application logic and Strategy/Observer contracts
- `src/main/java/domain`: orders, drivers, menus, and value objects
- `src/main/java/persistence`: in-memory record storage
- `src/test/java/service`: JUnit 5 and Mockito tests
- `docs/class-diagram.md`: UML class diagram

## Business rules

- Login accepts registered customer or manager credentials. Restaurant and menu
  lists show only open restaurants and available items.
- Order placement checks the restaurant, menu item ownership/availability,
  quantities, address, delivery zone, distance radius, and minimum order value.
  Unit prices are copied into immutable order items at placement.
- A scheduled order needs a future time. Express orders add 10 NIS to the
  distance delivery fee. The default fee is 5 NIS plus 2 NIS per kilometre.
- The order path is Pending → Confirmed → Preparing → Ready → Out for Delivery
  → Delivered. Only Pending orders can be cancelled. Delivered and cancelled
  orders cannot be changed.
- Driver selection can rank eligible drivers by proximity or ETA. Eligibility
  considers availability, capacity, vehicle distance limits, and electric
  vehicle range. Assignment reserves a driver; cancellation or delivery releases
  that driver.
- Food pricing, discounts, and delivery fees use replaceable strategies. Cash
  payment accepts the exact quoted total and records paid or rejected status.
- Customer, restaurant, and driver observers can receive assignment and status
  events through their respective notification gateways.

The in-memory data is lost when the process exits. Delivery distance is supplied
by the caller rather than calculated from a mapping service. The sample login
stores demonstration passwords in memory.

## SonarQube

The GitHub Actions workflow always runs `mvn verify`. To enable SonarQube analysis
on pushes, add repository secrets `SONAR_HOST_URL` and `SONAR_TOKEN`, then create a
SonarQube project for this Maven project. The analysis uses the JaCoCo XML report
generated in the build step.

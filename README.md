# Smart Food Delivery Management System

Java 8 source-compatible food delivery workflow with a JavaFX desktop client.
The application persists its state to a local file. `app.Main` starts the GUI;
`app.Main --console` starts the interactive console.

## Build and run

Use Maven 3.8 or newer and JDK 21 or newer for the JavaFX client. The business
code is compiled for Java 8 compatibility. CI uses JDK 25.

```sh
mvn clean verify
mvn javafx:run
```

On Windows, run the commands in a terminal with Maven and JDK 21 or newer on
`PATH`.
In IntelliJ, run the Maven goal `javafx:run`. To use the console, pass
`--console` to `app.Main`.

The console has two sample accounts:

| Role | Email | Password |
| --- | --- | --- |
| Customer | `ahmad@example.com` | `demo123` |
| Manager | `manager@example.com` | `manager123` |

The customer can browse restaurants and menus, place standard, express, or
scheduled orders, view and cancel orders, and pay cash. The manager can view
orders and drivers, assign a driver by nearest or fastest strategy, and advance
order status. Enter `0` at any menu to exit; logging out returns to the login
menu. Sample catalog and driver records are loaded at startup.

For a first order, log in as the customer and choose **Place order**. Select
restaurant `1`, standard order type `1`, city `Nablus`, a street, distance `3`,
menu item `1`, quantity `2`, then menu item `0` to finish. The order total will
be `71.00 NIS`. Log out with `7` to sign in as the manager and assign a driver.

The JaCoCo HTML report is generated at `target/site/jacoco/index.html` by
`mvn verify`. JUnit 5 tests cover valid and invalid order flows, pricing,
driver selection, order states, and type-specific rules. Mockito tests verify
notifications, payment, and clock interactions.

## JavaFX GUI

Run `app.Main` from IntelliJ to open the JavaFX sign-in page, or run
`mvn javafx:run`. To use the original console entry point, pass `--console` to
`app.Main`. The GUI uses OpenJFX 23.0.2 through Maven and the same `data/smart-food-delivery.dat`
file as the console. Customers can browse menus, build an order, choose
standard/express/scheduled delivery, cancel pending orders, and pay cash.
Managers can inspect orders and drivers, assign nearest/fastest drivers, and
advance legal order statuses. The application takes a lock beside the data
file so a second console/GUI instance cannot overwrite the snapshot while the
first instance is running. JavaFX 23 requires JDK 21 or newer; CI uses JDK 25.

## Local file persistence

The console stores users, restaurants, menu items, drivers, orders, order
statuses, payment statuses, scheduled times, and assigned-driver relationships
in `data/smart-food-delivery.dat`, relative to the directory from which the
application is started. The `data/` directory is ignored by Git because it is
runtime data, not source code.

On the first run, the demo accounts and sample catalog are seeded and saved.
On later runs, the saved snapshot is loaded instead, so saved orders and their
state survive a restart. Successful console mutations save a new snapshot.
Writes use a temporary file followed by an atomic replacement when the file
system supports it. A corrupt or unsupported file causes a clear startup error;
it is never silently replaced with demo data. The storage format is a versioned
Java snapshot intended for this application, not a server database.

## Project layout

- `src/main/java/app`: interactive console and entry point
- `src/main/java/service`: application logic and Strategy/Observer contracts
- `src/main/java/domain`: orders, drivers, menus, and value objects
- `src/main/java/persistence`: in-memory repositories and local file snapshots
- `src/test/java/app`: interactive console flow tests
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

## JaCoCo and SonarCloud

`mvn clean verify` runs JUnit tests and creates HTML and XML coverage reports
under `target/site/jacoco/`. Open `index.html` for the detailed coverage report.
The build enforces at least 80% line and instruction coverage.
Run `mvn javadoc:javadoc` to generate API documentation under `target/site/apidocs/`.

GitHub Actions runs the build, tests, and JaCoCo report on pushes and pull
requests. It also runs SonarCloud analysis on pushes and pull requests when
the repository secret `SONAR_TOKEN` is configured. The workflow uses organization
`thaermehdawi` and project key `thaermehdawi_Software-Project`; the SonarCloud
project and token must be set up by a repository administrator. SonarCloud
must also allow analysis of private projects while this repository is private;
otherwise the SonarCloud processing task fails during CI. SonarCloud
imports the JaCoCo XML report produced by the same build. When a token is
configured, the workflow waits for the SonarCloud Quality Gate result and fails
the analysis step if the gate does not pass.

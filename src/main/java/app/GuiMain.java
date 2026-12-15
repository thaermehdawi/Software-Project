package app;

import domain.DeliveryAddress;
import domain.CustomerNotification;
import domain.Driver;
import domain.Menu;
import domain.Order;
import domain.OrderRequestItem;
import domain.OrderStatus;
import domain.OrderType;
import domain.Restaurant;
import domain.User;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import service.DistanceDeliveryFeeStrategy;
import service.FastestDriverStrategy;
import service.NearestDriverStrategy;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Modern JavaFX presentation for the Smart Food Delivery workflow. */
public final class GuiMain extends Application {

    private static final Path DATA =
            Paths.get("data", "smart-food-delivery.dat");

    private final Path dataFile;
    private final ApplicationContext context;

    public GuiMain() {
        this(DATA);
    }

    GuiMain(Path dataFile) {
        this.dataFile = dataFile;
        this.context = new ApplicationContext(dataFile, Clock.systemDefaultZone());
    }

    private Stage stage;
    private User session;
    private SingleInstanceLock lock;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;

        try {
            lock = SingleInstanceLock.acquire(dataFile);
        } catch (RuntimeException e) {
            alert(Alert.AlertType.ERROR, "Startup error", e.getMessage());
            return;
        }

        primaryStage.setTitle("Smart Food Delivery");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(620);
        primaryStage.setOnCloseRequest(e -> closeLock());

        showLogin();
        primaryStage.show();
    }

    private void showLogin() {

        VBox root = new VBox(18);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(42));
        root.getStyleClass().add("login-page");

        Label title = new Label("Smart Food Delivery");
        title.getStyleClass().add("hero-title");

        Label subtitle =
                new Label("Sign in to order meals or manage deliveries");
        subtitle.getStyleClass().add("subtitle");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setMaxWidth(430);
        form.getStyleClass().add("login-card");

        // IDs added for TestFX
        TextField email = new TextField();
        email.setId("email");
        email.setPromptText("Email");

        PasswordField password = new PasswordField();
        password.setId("password");
        password.setPromptText("Password");

        form.add(new Label("Email"), 0, 0);
        form.add(email, 1, 0);
        form.add(new Label("Password"), 0, 1);
        form.add(password, 1, 1);

        Button signIn = new Button("Sign in");
        signIn.getStyleClass().add("primary-button");

        Button exit = new Button("Exit");

        HBox buttons = new HBox(10, signIn, exit);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        form.add(buttons, 1, 2);

        Label demo = new Label(
                "Customer: ahmad@example.com / demo123    •    "
                + "Manager: manager@example.com / manager123"
        );
        demo.getStyleClass().add("hint");

        signIn.setOnAction(e -> {
            try {
                session = context.auth().login(
                        email.getText().trim(),
                        password.getText()
                );
                showHome();
            } catch (RuntimeException ex) {
                alert(
                        Alert.AlertType.ERROR,
                        "Sign-in failed",
                        ex.getMessage()
                );
            }
        });

        exit.setOnAction(e -> stage.close());
        password.setOnAction(e -> signIn.fire());

        root.getChildren().addAll(title, subtitle, form, demo);

        setScene(root);
    }

    private void showHome() {

        BorderPane root = new BorderPane();

        root.setLeft(sidebar());
        root.setTop(topbar());

        if ("CUSTOMER".equals(session.getRole())) {
            showCustomer(root);
        } else {
            showManager(root);
        }

        setScene(root);
    }

    private VBox sidebar() {

        VBox side = new VBox(10);
        side.setPadding(new Insets(22, 14, 22, 14));
        side.setPrefWidth(190);
        side.getStyleClass().add("sidebar");

        Label brand = new Label("SMART\nDELIVERY");
        brand.getStyleClass().add("brand");
        side.getChildren().add(brand);

        if ("CUSTOMER".equals(session.getRole())) {

            Button order = navButton("Order food");
            Button mine = navButton("My orders");
            Button note = navButton("Notifications");

            order.setOnAction(e ->
                    ((BorderPane) stage.getScene().getRoot())
                            .setCenter(customerOrder())
            );

            mine.setOnAction(e ->
                    ((BorderPane) stage.getScene().getRoot())
                            .setCenter(customerOrders())
            );

            note.setOnAction(e ->
                    ((BorderPane) stage.getScene().getRoot())
                            .setCenter(notificationPage())
            );

            side.getChildren().addAll(order, mine, note);

        } else {

            Button orders = navButton("Orders");
            Button drivers = navButton("Drivers");
            Button catalog = navButton("Restaurants & menus");

            orders.setOnAction(e ->
                    ((BorderPane) stage.getScene().getRoot())
                            .setCenter(managerOrders())
            );

            drivers.setOnAction(e ->
                    ((BorderPane) stage.getScene().getRoot())
                            .setCenter(managerDrivers())
            );

            catalog.setOnAction(e ->
                    ((BorderPane) stage.getScene().getRoot())
                            .setCenter(catalog())
            );

            side.getChildren().addAll(orders, drivers, catalog);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logout = navButton("Log out");
        logout.setOnAction(e -> showLogin());

        side.getChildren().addAll(spacer, logout);

        return side;
    }

    private HBox topbar() {

        HBox top = new HBox();
        top.setPadding(new Insets(18, 24, 18, 24));
        top.setAlignment(Pos.CENTER_LEFT);

        Label welcome =
                new Label("Welcome, " + session.getName());

        welcome.getStyleClass().add("page-title");

        top.getChildren().add(welcome);

        return top;
    }

    private Button navButton(String text) {

        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.getStyleClass().add("nav-button");

        return b;
    }

    private void showCustomer(BorderPane root) {
        root.setCenter(customerOrder());
    }

    private void showManager(BorderPane root) {
        root.setCenter(managerOrders());
    }

    private VBox customerOrder() {

        VBox root = page(
                "Order food",
                "Choose a restaurant and add meals to your cart."
        );

        ComboBox<Restaurant> restaurants =
                new ComboBox<>(
                        FXCollections.observableArrayList(
                                context.restaurants().getOpenRestaurants()
                        )
                );

        restaurants.setPromptText("Choose a restaurant");
        restaurants.setPrefWidth(320);
        restaurants.setConverter(new StringConverter<Restaurant>() {
            @Override
            public String toString(Restaurant restaurant) {
                return restaurant == null ? "" : restaurant.getName();
            }

            @Override
            public Restaurant fromString(String value) {
                return null;
            }
        });
        restaurants.getSelectionModel().selectFirst();

        VBox menuRows = new VBox(8);
        menuRows.setPadding(new Insets(10));

        Map<Integer, Spinner<Integer>> quantities =
                new LinkedHashMap<>();

        TextArea cart = new TextArea();
        cart.setEditable(false);
        cart.setPrefRowCount(4);
        cart.setPromptText("Your cart is empty");

        Runnable refresh = () -> {

            menuRows.getChildren().clear();
            quantities.clear();

            Restaurant r = restaurants.getValue();

            if (r == null) {
                menuRows.getChildren().add(
                        new Label(
                                "Select a restaurant to see its available menu."
                        )
                );
                return;
            }

            for (Menu item :
                    context.menus().getAvailableMenuItems(r.getId())) {

                HBox row = new HBox(14);
                row.setAlignment(Pos.CENTER_LEFT);

                Label name = new Label(item.getName());
                name.setPrefWidth(240);

                Label price =
                        new Label(money(item.getPrice()) + " NIS");

                Spinner<Integer> qty =
                        new Spinner<>(0, 20, 0);

                qty.setPrefWidth(90);

                quantities.put(item.getId(), qty);

                row.getChildren().addAll(
                        name,
                        price,
                        new Label("Quantity"),
                        qty
                );

                menuRows.getChildren().add(row);
            }
        };

        restaurants.setOnAction(e -> refresh.run());

        Button checkout =
                new Button("Review cart and checkout");

        checkout.getStyleClass().add("primary-button");

        checkout.setOnAction(e -> {

            Restaurant r = restaurants.getValue();

            if (r == null) {
                alert(
                        Alert.AlertType.WARNING,
                        "Choose a restaurant",
                        "Select a restaurant first."
                );
                return;
            }

            List<OrderRequestItem> chosen =
                    new ArrayList<>();

            StringBuilder summary =
                    new StringBuilder();

            for (Menu m :
                    context.menus().getAvailableMenuItems(r.getId())) {

                int q =
                        quantities.get(m.getId()).getValue();

                if (q > 0) {

                    chosen.add(
                            new OrderRequestItem(m.getId(), q)
                    );

                    summary.append(m.getName())
                            .append("  ×  ")
                            .append(q)
                            .append("\n");
                }
            }

            if (chosen.isEmpty()) {
                alert(
                        Alert.AlertType.WARNING,
                        "Cart is empty",
                        "Choose at least one meal."
                );
                return;
            }

            cart.setText(summary.toString());

            checkout(r, chosen);
        });

        refresh.run();

        root.getChildren().addAll(
                new Label("Restaurant"),
                restaurants,
                new Separator(),
                new Label("Available meals"),
                new ScrollPane(menuRows),
                new Label("Cart"),
                cart,
                checkout
        );

        return root;
    }

    private void checkout(
            Restaurant restaurant,
            List<OrderRequestItem> selected) {

        GridPane form = new GridPane();

        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(8));

        TextField city = new TextField("Nablus");
        TextField street = new TextField();
        TextField distance = new TextField("5");
        TextField schedule = new TextField();

        ComboBox<OrderType> type =
                new ComboBox<>(
                        FXCollections.observableArrayList(
                                OrderType.values()
                        )
                );

        type.setValue(OrderType.STANDARD);

        Label estimate = new Label();

        form.addRow(0, new Label("City"), city);
        form.addRow(1, new Label("Street and building"), street);
        form.addRow(2, new Label("Distance (km)"), distance);
        form.addRow(3, new Label("Delivery type"), type);
        form.addRow(4, new Label("Scheduled time"), schedule);
        form.addRow(
                5,
                new Label("Estimated subtotal / fee / total"),
                estimate
        );

        double subtotal = 0;

        for (OrderRequestItem i : selected) {

            subtotal +=
                    context.menus()
                            .getMenuItem(i.getMenuItemId())
                            .getPrice()
                            * i.getQuantity();
        }

        final double foodTotal = subtotal;

        Runnable update = () -> {

            try {

                double fee =
                        new DistanceDeliveryFeeStrategy().fee(
                                Double.parseDouble(
                                        distance.getText()
                                ),
                                type.getValue()
                        );

                estimate.setText(
                        money(foodTotal)
                        + " / "
                        + money(fee)
                        + " / "
                        + money(foodTotal + fee)
                        + " NIS"
                );

            } catch (RuntimeException ex) {

                estimate.setText("Enter a valid distance");
            }
        };

        type.setOnAction(e -> update.run());

        distance.textProperty().addListener(
                (obs, old, val) -> update.run()
        );

        update.run();

        type.setOnAction(e -> {
            schedule.setDisable(
                    type.getValue() != OrderType.SCHEDULED
            );
            update.run();
        });

        schedule.setDisable(true);

        ButtonType confirm =
                new ButtonType(
                        "Place order",
                        ButtonBar.ButtonData.OK_DONE
                );

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Checkout");
        dialog.setHeaderText(
                "Confirm your delivery details"
        );

        dialog.getDialogPane().setContent(form);

        dialog.getDialogPane()
                .getButtonTypes()
                .addAll(confirm, ButtonType.CANCEL);

        dialog.setResultConverter(b -> b);

        if (dialog.showAndWait()
                .orElse(ButtonType.CANCEL) != confirm) {
            return;
        }

        try {

            OrderType chosenType = type.getValue();

            LocalDateTime when =
                    chosenType == OrderType.SCHEDULED
                            ? LocalDateTime.parse(
                                    schedule.getText().trim()
                            )
                            : null;

            Order o =
                    context.orders().placeOrder(
                            session.getId(),
                            restaurant.getId(),
                            selected,
                            new DeliveryAddress(
                                    city.getText(),
                                    street.getText(),
                                    Double.parseDouble(
                                            distance.getText()
                                    )
                            ),
                            chosenType,
                            when
                    );

            context.save();

            alert(
                    Alert.AlertType.INFORMATION,
                    "Order placed",
                    "Order #" + o.getId()
                    + "\nTotal: "
                    + money(o.getTotalPrice())
                    + " NIS"
            );

        } catch (RuntimeException ex) {

            alert(
                    Alert.AlertType.ERROR,
                    "Could not place order",
                    ex.getMessage()
            );
        }
    }

    private VBox customerOrders() {

        VBox root = page(
                "My orders",
                "Only your orders are shown here."
        );

        TextArea area = new TextArea();
        area.setEditable(false);

        TextField id = new TextField();
        id.setPromptText("Order ID");

        TextField amount = new TextField();
        amount.setPromptText("Exact cash amount");

        Button refresh = new Button("Refresh");
        Button cancel = new Button("Cancel pending");
        Button pay = new Button("Pay cash");

        Runnable reload = () ->
                area.setText(
                        orderText(
                                context.orders()
                                        .getOrdersByCustomer(
                                                session.getId()
                                        )
                        )
                );

        refresh.setOnAction(e -> reload.run());

        cancel.setOnAction(e -> action(() -> {
            own(Integer.parseInt(id.getText()));
            context.orders().cancelOrder(
                    Integer.parseInt(id.getText())
            );
            context.save();
            reload.run();
        }));

        pay.setOnAction(e -> action(() -> {

            own(Integer.parseInt(id.getText()));

            boolean ok =
                    context.orders().processCashPayment(
                            Integer.parseInt(id.getText()),
                            Double.parseDouble(
                                    amount.getText()
                            )
                    );

            context.save();

            alert(
                    ok
                            ? Alert.AlertType.INFORMATION
                            : Alert.AlertType.WARNING,
                    "Cash payment",
                    ok
                            ? "Payment accepted."
                            : "Payment rejected."
            );

            reload.run();
        }));

        HBox actions = new HBox(
                8,
                id,
                cancel,
                amount,
                pay,
                refresh
        );

        root.getChildren().addAll(actions, area);

        VBox.setVgrow(area, Priority.ALWAYS);

        reload.run();

        return root;
    }

    private VBox managerOrders() {

        VBox root = page(
                "Orders",
                "Assign drivers and advance orders through their legal lifecycle."
        );

        TextArea area = new TextArea();
        area.setEditable(false);

        TextField id = new TextField();
        id.setPromptText("Order ID");

        ComboBox<String> strategy =
                new ComboBox<>(
                        FXCollections.observableArrayList(
                                "Nearest",
                                "Fastest"
                        )
                );

        strategy.setValue("Nearest");

        ComboBox<OrderStatus> status =
                new ComboBox<>(
                        FXCollections.observableArrayList(
                                OrderStatus.values()
                        )
                );

        Button refresh = new Button("Refresh");
        Button assign = new Button("Assign driver");
        Button update = new Button("Update status");

        Runnable reload = () ->
                area.setText(
                        orderText(
                                context.orders().getAllOrders()
                        )
                );

        refresh.setOnAction(e -> reload.run());

        assign.setOnAction(e -> action(() -> {

            Driver d =
                    context.orders().assignDriver(
                            Integer.parseInt(id.getText()),
                            context.drivers(),
                            "Nearest".equals(
                                    strategy.getValue()
                            )
                                    ? new NearestDriverStrategy()
                                    : new FastestDriverStrategy()
                    );

            context.save();

            alert(
                    Alert.AlertType.INFORMATION,
                    "Driver assigned",
                    "Driver #" + d.getId() + " assigned."
            );

            reload.run();
        }));

        update.setOnAction(e -> action(() -> {

            context.orders().updateOrderStatus(
                    Integer.parseInt(id.getText()),
                    status.getValue().name()
            );

            context.save();
            reload.run();
        }));

        root.getChildren().addAll(
                new HBox(
                        8,
                        id,
                        strategy,
                        assign,
                        status,
                        update,
                        refresh
                ),
                area
        );

        VBox.setVgrow(area, Priority.ALWAYS);

        reload.run();

        return root;
    }

    private VBox managerDrivers() {

        VBox root = page(
                "Drivers",
                "Availability and vehicle information."
        );

        TextArea a = new TextArea();
        a.setEditable(false);

        for (Driver d : context.drivers()) {

            a.appendText(
                    "#" + d.getId()
                    + "  " + d.getType()
                    + "  "
                    + (d.isAvailable() ? "Available" : "Busy")
                    + "  ETA "
                    + d.getEstimatedDeliveryMinutes()
                    + " min\n"
            );
        }

        root.getChildren().add(a);

        VBox.setVgrow(a, Priority.ALWAYS);

        return root;
    }

    private VBox catalog() {

        VBox root = page(
                "Restaurants & menus",
                "Current restaurant and menu availability."
        );

        TextArea a = new TextArea();
        a.setEditable(false);

        for (Restaurant r :
                context.restaurants().getAllRestaurants()) {

            a.appendText(
                    r.getName()
                    + "  •  "
                    + (r.isOpen() ? "Open" : "Closed")
                    + "\n"
            );

            for (Menu m :
                    context.menus()
                            .getMenuByRestaurant(r.getId())) {

                a.appendText(
                        "    "
                        + m.getName()
                        + "  "
                        + money(m.getPrice())
                        + " NIS  •  "
                        + (
                                m.isAvailable()
                                        ? "Available"
                                        : "Unavailable"
                        )
                        + "\n"
                );
            }
        }

        root.getChildren().add(a);

        VBox.setVgrow(a, Priority.ALWAYS);

        return root;
    }

    private VBox notificationPage() {

        VBox root = page(
                "Notifications",
                "Order and delivery updates."
        );

        TextArea notifications = new TextArea();
        notifications.setEditable(false);
        StringBuilder text = new StringBuilder();
        for (CustomerNotification notification : context.notificationsFor(session.getId())) {
            text.append(notification.getCreatedAt().format(
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                    .append("  ").append(notification.getMessage()).append('\n');
        }
        notifications.setText(text.length() == 0 ? "No notifications yet.\n" : text.toString());

        root.getChildren().add(notifications);

        VBox.setVgrow(notifications, Priority.ALWAYS);

        return root;
    }

    private VBox page(String title, String subtitle) {

        VBox p = new VBox(14);

        p.setPadding(
                new Insets(8, 28, 28, 28)
        );

        Label t = new Label(title);
        t.getStyleClass().add("page-title");

        Label s = new Label(subtitle);
        s.getStyleClass().add("subtitle");

        p.getChildren().addAll(t, s);

        return p;
    }

    private void setScene(Region root) {

        Scene scene =
                new Scene(root, 1100, 720);

        java.net.URL css =
                getClass().getResource("/app.css");

        if (css != null) {
            scene.getStylesheets().add(
                    css.toExternalForm()
            );
        }

        stage.setScene(scene);
    }

    private void action(Runnable r) {

        try {
            r.run();
        } catch (RuntimeException e) {
            alert(
                    Alert.AlertType.ERROR,
                    "Action failed",
                    e.getMessage()
            );
        }
    }

    private Order own(int id) {

        Order o =
                context.orders().getOrder(id);

        if (o.getCustomerId() != session.getId()) {
            throw new IllegalArgumentException(
                    "This order does not belong to you"
            );
        }

        return o;
    }

    private String orderText(List<Order> os) {

        StringBuilder s = new StringBuilder();

        for (Order o : os) {

            s.append("Order #")
                    .append(o.getId())
                    .append("  •  ")
                    .append(o.getType())
                    .append("  •  ")
                    .append(o.getOrderStatus())
                    .append("  •  total ")
                    .append(money(o.getTotalPrice()))
                    .append(" NIS  •  payment ")
                    .append(o.getPaymentStatus())
                    .append("  •  driver ")
                    .append(
                            o.getAssignedDriver() == null
                                    ? "none"
                                    : o.getAssignedDriver().getId()
                    )
                    .append("\n");
        }

        return s.toString();
    }

    private static String money(double value) {

        return String.format(
                java.util.Locale.ROOT,
                "%.2f",
                value
        );
    }

    private void alert(
            Alert.AlertType type,
            String title,
            String text) {

        Alert a = new Alert(type);

        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(text);

        a.showAndWait();
    }

    private void closeLock() {

        try {
            if (lock != null) {
                lock.close();
            }
        } catch (Exception ignored) {
        }
    }
}

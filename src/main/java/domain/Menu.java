package domain;
import java.io.Serializable;

public class Menu implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private int restaurantId;
    private String name;
    private String description;
    private double price;
    private boolean available;
    public Menu(int id, int restaurantId, String name,
                    String description, double price, boolean available) {
        this.setId(id);
        this.setRestaurantId(restaurantId);
        this.setName(name);
        this.setDescription(description);
        this.setPrice(price);
        this.setAvailable(available);
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public int getRestaurantId() {
        return restaurantId;
    }
    public void setRestaurantId(int restaurantId) {
        this.restaurantId = restaurantId;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public double getPrice() {
        return price;
    }
    public void setPrice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Price must be a finite non-negative number");
        }
        this.price = price;
    }
    public boolean isAvailable() {
        return available;
    }
    public void setAvailable(boolean available) {
        this.available = available;
    }
}

package domain;
import java.io.Serializable;

public class Restaurant implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String name;
    private String address;
    private String phone;
    private boolean isOpen;
    private double deliveryRadiusKm = 15;
    private double minimumOrderValue = 0;
    public Restaurant(int id, String name, String address,
                      String phone, boolean isOpen) {
        this.setId(id);
        this.setName(name);
        this.setAddress(address);
        this.setPhone(phone);
        this.setOpen(isOpen);
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getAddress() {
        return address;
    }
    public void setAddress(String address) {
        this.address = address;
    }
    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }
    public boolean isOpen() {
        return isOpen;
    }
    public void setOpen(boolean isOpen) {
        this.isOpen = isOpen;
    }
    public double getDeliveryRadiusKm() { return deliveryRadiusKm; }
    public void setDeliveryRadiusKm(double deliveryRadiusKm) {
        if (!Double.isFinite(deliveryRadiusKm) || deliveryRadiusKm < 0) {
            throw new IllegalArgumentException("Invalid delivery radius");
        }
        this.deliveryRadiusKm = deliveryRadiusKm;
    }
    public double getMinimumOrderValue() { return minimumOrderValue; }
    public void setMinimumOrderValue(double minimumOrderValue) {
        if (!Double.isFinite(minimumOrderValue) || minimumOrderValue < 0) {
            throw new IllegalArgumentException("Invalid minimum order value");
        }
        this.minimumOrderValue = minimumOrderValue;
    }
}

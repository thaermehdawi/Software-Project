package domain;
import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String name;
    private String email;
    private String password;
    private String role;
    public User(int id, String name, String email,
                String password, String role) {
        this.setId(id);
        this.setName(name);
        this.setEmail(email);
        this.setPassword(password);
        this.setRole(role);
    }
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		if (password == null || password.isEmpty()) {
			throw new IllegalArgumentException("Password cannot be empty");
		}
		this.password = password;
	}
	public String getRole() {
		return role;
	}
	public void setRole(String role) {
		if (!"CUSTOMER".equals(role) && !"MANAGER".equals(role)) {
			throw new IllegalArgumentException("Role must be CUSTOMER or MANAGER");
		}
		this.role = role;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		if (email == null || !email.contains("@") || email.trim().isEmpty()) {
			throw new IllegalArgumentException("Invalid email");
		}
		this.email = email;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
}

package models;

/**
 * Base class representing a human entity.
 * Demonstrates: Encapsulation
 */
public class Person {

    private String name;
    private String email;
    private String phone;

    public Person(String name, String email, String phone) {
        setName(name);
        setEmail(email);
        setPhone(phone);
    }

    // ── Getters & Setters (Encapsulation) ─────────────────────────────────
    public String getName()  { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    public void setName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name cannot be empty.");
        this.name = name.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@"))
            throw new IllegalArgumentException("Invalid email address.");
        this.email = email.trim().toLowerCase();
    }

    public void setPhone(String phone) {
        if (phone == null || !phone.trim().matches("\\d{10}"))
            throw new IllegalArgumentException("Phone must be exactly 10 digits.");
        this.phone = phone.trim();
    }
}

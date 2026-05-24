package app.model;

// Model class untuk entitas User. Merepresentasikan data pengguna aplikasi.
public class User {
    private int id;
    private String username;
    private String password;
    private String name;

    // Constructor kosong
    public User() {}

    // Constructor lengkap
    public User(int id, String username, String password, String name) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.name = name;
    }

    // Constructor tanpa id (untuk registrasi)
    public User(String username, String password, String name) {
        this.username = username;
        this.password = password;
        this.name = name;
    }

    // Getter dan Setter (Encapsulation)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', name='" + name + "'}";
    }
}

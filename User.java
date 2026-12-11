public class User extends BaseEntity {
    private String username, fullName, role;

    public User(int id, String username, String fullName, String role) {
        setId(id);
        this.username = username;
        this.fullName = fullName;
        this.role = role;
    }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getRole() { return role; }

    @Override
    public String getDisplayName() { return fullName + " (" + role + ")"; }
}

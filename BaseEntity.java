    public abstract class BaseEntity {
    private int id;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // Each subclass decides how it is displayed (polymorphism)
    public abstract String getDisplayName();

    @Override
    public String toString() { return getDisplayName(); }
}

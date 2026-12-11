import java.sql.SQLException;
import java.util.List;

public abstract class BaseDAO<T extends BaseEntity> {
    public abstract List<T> findAll() throws SQLException;
    public abstract void insert(T item) throws SQLException;
    public abstract void update(T item) throws SQLException;
    public abstract void delete(int id) throws SQLException;
}
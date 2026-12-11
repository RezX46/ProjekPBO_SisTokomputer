import java.util.List;

// kontrak operasi CRUD untuk semua DAO
public interface GenericDAO<T> {
    boolean insert(T entity);

    T findById(int id);

    List<T> findAll();

    boolean update(T entity);

    boolean delete(int id);
}

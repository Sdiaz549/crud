package crud.repository;

import java.util.List;

public interface CrudRepository<T> {
    void guardar(T entidad);
    T buscar(int id);
    List<T> listar();
    boolean actualizar(T entidad);
    boolean eliminar(int id);
}

package proyectofinal.dao;

import java.util.List;
import proyectofinal.exceptions.DatabaseException;

public interface DAO<T> {
    void guardar(T t) throws DatabaseException;
    T obtener(String id) throws DatabaseException;
    void actualizar(T t) throws DatabaseException;
    void eliminar(String id) throws DatabaseException;
    List<T> obtenerTodos() throws DatabaseException;
}

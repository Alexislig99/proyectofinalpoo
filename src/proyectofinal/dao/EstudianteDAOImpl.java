package proyectofinal.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import java.util.ArrayList;
import java.util.List;
import proyectofinal.exceptions.DatabaseException;
import proyectofinal.model.Estudiante;

public class EstudianteDAOImpl implements DAO<Estudiante> {
    private final MongoCollection<Document> collection;

    public EstudianteDAOImpl() throws DatabaseException {
        MongoDatabase db = MongoDBConnection.getInstance().getDatabase();
        this.collection = db.getCollection("estudiantes");
    }

    private Document toDocument(Estudiante estudiante) {
        return new Document("cedula", estudiante.getCedula())
                .append("nombre", estudiante.getNombre())
                .append("apellido", estudiante.getApellido())
                .append("email", estudiante.getEmail())
                .append("telefono", estudiante.getTelefono())
                .append("fechaNacimiento", estudiante.getFechaNacimiento());
    }

    private Estudiante fromDocument(Document doc) {
        if (doc == null) return null;
        return new Estudiante(
                doc.getString("cedula"),
                doc.getString("nombre"),
                doc.getString("apellido"),
                doc.getString("email"),
                doc.getString("telefono"),
                doc.getString("fechaNacimiento")
        );
    }

    @Override
    public void guardar(Estudiante estudiante) throws DatabaseException {
        try {
            // Verificar duplicado
            if (obtener(estudiante.getCedula()) != null) {
                throw new DatabaseException("El estudiante con cédula " + estudiante.getCedula() + " ya está registrado.");
            }
            collection.insertOne(toDocument(estudiante));
        } catch (Exception e) {
            throw new DatabaseException("Error al guardar el estudiante: " + e.getMessage(), e);
        }
    }

    @Override
    public Estudiante obtener(String cedula) throws DatabaseException {
        try {
            Document doc = collection.find(Filters.eq("cedula", cedula)).first();
            return fromDocument(doc);
        } catch (Exception e) {
            throw new DatabaseException("Error al buscar estudiante por cédula: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Estudiante estudiante) throws DatabaseException {
        try {
            collection.replaceOne(Filters.eq("cedula", estudiante.getCedula()), toDocument(estudiante));
        } catch (Exception e) {
            throw new DatabaseException("Error al actualizar el estudiante: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String cedula) throws DatabaseException {
        try {
            collection.deleteOne(Filters.eq("cedula", cedula));
        } catch (Exception e) {
            throw new DatabaseException("Error al eliminar el estudiante: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Estudiante> obtenerTodos() throws DatabaseException {
        List<Estudiante> lista = new ArrayList<>();
        try {
            for (Document doc : collection.find()) {
                lista.add(fromDocument(doc));
            }
        } catch (Exception e) {
            throw new DatabaseException("Error al listar los estudiantes: " + e.getMessage(), e);
        }
        return lista;
    }
}

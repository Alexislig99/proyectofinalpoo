package proyectofinal.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import java.util.ArrayList;
import java.util.List;
import proyectofinal.exceptions.DatabaseException;
import proyectofinal.model.Docente;

public class DocenteDAOImpl implements DAO<Docente> {
    private final MongoCollection<Document> collection;

    public DocenteDAOImpl() throws DatabaseException {
        MongoDatabase db = MongoDBConnection.getInstance().getDatabase();
        this.collection = db.getCollection("docentes");
    }

    private Document toDocument(Docente docente) {
        return new Document("cedula", docente.getCedula())
                .append("nombre", docente.getNombre())
                .append("apellido", docente.getApellido())
                .append("email", docente.getEmail())
                .append("telefono", docente.getTelefono())
                .append("especialidad", docente.getEspecialidad());
    }

    private Docente fromDocument(Document doc) {
        if (doc == null) return null;
        return new Docente(
                doc.getString("cedula"),
                doc.getString("nombre"),
                doc.getString("apellido"),
                doc.getString("email"),
                doc.getString("telefono"),
                doc.getString("especialidad")
        );
    }

    @Override
    public void guardar(Docente docente) throws DatabaseException {
        try {
            // Verificar duplicado
            if (obtener(docente.getCedula()) != null) {
                throw new DatabaseException("El docente con cédula " + docente.getCedula() + " ya está registrado.");
            }
            collection.insertOne(toDocument(docente));
        } catch (Exception e) {
            throw new DatabaseException("Error al guardar el docente: " + e.getMessage(), e);
        }
    }

    @Override
    public Docente obtener(String cedula) throws DatabaseException {
        try {
            Document doc = collection.find(Filters.eq("cedula", cedula)).first();
            return fromDocument(doc);
        } catch (Exception e) {
            throw new DatabaseException("Error al buscar docente por cédula: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Docente docente) throws DatabaseException {
        try {
            collection.replaceOne(Filters.eq("cedula", docente.getCedula()), toDocument(docente));
        } catch (Exception e) {
            throw new DatabaseException("Error al actualizar el docente: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String cedula) throws DatabaseException {
        try {
            collection.deleteOne(Filters.eq("cedula", cedula));
        } catch (Exception e) {
            throw new DatabaseException("Error al eliminar el docente: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Docente> obtenerTodos() throws DatabaseException {
        List<Docente> lista = new ArrayList<>();
        try {
            for (Document doc : collection.find()) {
                lista.add(fromDocument(doc));
            }
        } catch (Exception e) {
            throw new DatabaseException("Error al listar los docentes: " + e.getMessage(), e);
        }
        return lista;
    }
}

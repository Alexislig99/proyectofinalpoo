package proyectofinal.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import java.util.ArrayList;
import java.util.List;
import proyectofinal.exceptions.DatabaseException;
import proyectofinal.model.Asignatura;

public class AsignaturaDAOImpl implements DAO<Asignatura> {
    private final MongoCollection<Document> collection;

    public AsignaturaDAOImpl() throws DatabaseException {
        MongoDatabase db = MongoDBConnection.getInstance().getDatabase();
        this.collection = db.getCollection("asignaturas");
    }

    private Document toDocument(Asignatura asignatura) {
        return new Document("codigo", asignatura.getCodigo())
                .append("nombre", asignatura.getNombre())
                .append("creditos", asignatura.getCreditos())
                .append("docenteCedula", asignatura.getDocenteCedula());
    }

    private Asignatura fromDocument(Document doc) {
        if (doc == null) return null;
        return new Asignatura(
                doc.getString("codigo"),
                doc.getString("nombre"),
                doc.getInteger("creditos"),
                doc.getString("docenteCedula")
        );
    }

    @Override
    public void guardar(Asignatura asignatura) throws DatabaseException {
        try {
            if (obtener(asignatura.getCodigo()) != null) {
                throw new DatabaseException("La asignatura con código " + asignatura.getCodigo() + " ya está registrada.");
            }
            collection.insertOne(toDocument(asignatura));
        } catch (Exception e) {
            throw new DatabaseException("Error al guardar la asignatura: " + e.getMessage(), e);
        }
    }

    @Override
    public Asignatura obtener(String codigo) throws DatabaseException {
        try {
            Document doc = collection.find(Filters.eq("codigo", codigo)).first();
            return fromDocument(doc);
        } catch (Exception e) {
            throw new DatabaseException("Error al buscar asignatura por código: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Asignatura asignatura) throws DatabaseException {
        try {
            collection.replaceOne(Filters.eq("codigo", asignatura.getCodigo()), toDocument(asignatura));
        } catch (Exception e) {
            throw new DatabaseException("Error al actualizar la asignatura: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws DatabaseException {
        try {
            collection.deleteOne(Filters.eq("codigo", codigo));
        } catch (Exception e) {
            throw new DatabaseException("Error al eliminar la asignatura: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Asignatura> obtenerTodos() throws DatabaseException {
        List<Asignatura> lista = new ArrayList<>();
        try {
            for (Document doc : collection.find()) {
                lista.add(fromDocument(doc));
            }
        } catch (Exception e) {
            throw new DatabaseException("Error al listar las asignaturas: " + e.getMessage(), e);
        }
        return lista;
    }
}

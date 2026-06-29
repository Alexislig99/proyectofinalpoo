package proyectofinal.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.util.ArrayList;
import java.util.List;
import proyectofinal.exceptions.DatabaseException;
import proyectofinal.model.Matricula;

public class MatriculaDAOImpl implements DAO<Matricula> {
    private final MongoCollection<Document> collection;

    public MatriculaDAOImpl() throws DatabaseException {
        MongoDatabase db = MongoDBConnection.getInstance().getDatabase();
        this.collection = db.getCollection("matriculas");
    }

    private Document toDocument(Matricula matricula) {
        Document doc = new Document()
                .append("estudianteCedula", matricula.getEstudianteCedula())
                .append("periodo", matricula.getPeriodo())
                .append("fecha", matricula.getFecha())
                .append("asignaturasCodigos", matricula.getAsignaturasCodigos());
        
        if (matricula.getId() != null && !matricula.getId().isEmpty()) {
            doc.append("_id", new ObjectId(matricula.getId()));
        }
        return doc;
    }

    @SuppressWarnings("unchecked")
    private Matricula fromDocument(Document doc) {
        if (doc == null) return null;
        ObjectId oid = doc.getObjectId("_id");
        String idStr = oid != null ? oid.toHexString() : "";
        List<String> codigos = (List<String>) doc.get("asignaturasCodigos");
        if (codigos == null) {
            codigos = new ArrayList<>();
        }
        return new Matricula(
                idStr,
                doc.getString("estudianteCedula"),
                doc.getString("periodo"),
                doc.getString("fecha"),
                codigos
        );
    }

    @Override
    public void guardar(Matricula matricula) throws DatabaseException {
        try {
            Document doc = toDocument(matricula);
            collection.insertOne(doc);
            // Capturar el ID generado por MongoDB
            ObjectId generatedId = doc.getObjectId("_id");
            if (generatedId != null) {
                matricula.setId(generatedId.toHexString());
            }
        } catch (Exception e) {
            throw new DatabaseException("Error al guardar la matrícula: " + e.getMessage(), e);
        }
    }

    @Override
    public Matricula obtener(String id) throws DatabaseException {
        try {
            if (id == null || id.isEmpty()) return null;
            Document doc = collection.find(Filters.eq("_id", new ObjectId(id))).first();
            return fromDocument(doc);
        } catch (Exception e) {
            throw new DatabaseException("Error al buscar matrícula por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Matricula matricula) throws DatabaseException {
        try {
            if (matricula.getId() == null || matricula.getId().isEmpty()) {
                throw new DatabaseException("No se puede actualizar una matrícula sin ID.");
            }
            collection.replaceOne(Filters.eq("_id", new ObjectId(matricula.getId())), toDocument(matricula));
        } catch (Exception e) {
            throw new DatabaseException("Error al actualizar la matrícula: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String id) throws DatabaseException {
        try {
            if (id == null || id.isEmpty()) return;
            collection.deleteOne(Filters.eq("_id", new ObjectId(id)));
        } catch (Exception e) {
            throw new DatabaseException("Error al eliminar la matrícula: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Matricula> obtenerTodos() throws DatabaseException {
        List<Matricula> lista = new ArrayList<>();
        try {
            for (Document doc : collection.find()) {
                lista.add(fromDocument(doc));
            }
        } catch (Exception e) {
            throw new DatabaseException("Error al listar las matrículas: " + e.getMessage(), e);
        }
        return lista;
    }
}

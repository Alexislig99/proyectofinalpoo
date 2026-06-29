package proyectofinal.dao;

import com.mongodb.MongoClient;
import com.mongodb.MongoClientURI;
import com.mongodb.client.MongoDatabase;
import proyectofinal.exceptions.DatabaseException;

public class MongoDBConnection {
    private static MongoDBConnection instance;
    private MongoClient mongoClient;
    private MongoDatabase database;
    
    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "gestion_academica";

    private MongoDBConnection() throws DatabaseException {
        try {
            // Configurar URI y cliente
            MongoClientURI uri = new MongoClientURI(CONNECTION_STRING);
            this.mongoClient = new MongoClient(uri);
            this.database = mongoClient.getDatabase(DATABASE_NAME);
            
            // Forzar una operación simple para validar que el servidor está activo y responde
            this.database.runCommand(new org.bson.Document("ping", 1));
        } catch (Exception e) {
            throw new DatabaseException("No se pudo conectar a MongoDB. Asegúrese de que el servicio está activo en " + CONNECTION_STRING, e);
        }
    }

    public static synchronized MongoDBConnection getInstance() throws DatabaseException {
        if (instance == null) {
            instance = new MongoDBConnection();
        }
        return instance;
    }

    public MongoDatabase getDatabase() {
        return database;
    }

    public void closeConnection() {
        if (mongoClient != null) {
            mongoClient.close();
            instance = null;
        }
    }
}

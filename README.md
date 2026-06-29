# Sistema de Gestión Académica - ESPE (Guía Técnica del Proyecto)

Este documento detalla el diseño de software, la arquitectura, los componentes y el flujo de ejecución del **Sistema de Gestión Académica** desarrollado para la materia de **Programación Orientada a Objetos (POO)**. Está diseñado como una guía de estudio completa para la sustentación del proyecto ante el docente evaluador.

---

## 📐 1. Arquitectura del Sistema: Modelo-Vista-Controlador (MVC)

El proyecto está diseñado bajo el patrón arquitectónico **MVC**, garantizando la **separación de responsabilidades** (Single Responsibility Principle de SOLID):

*   **Modelo (`proyectofinal.model` y `proyectofinal.dao`)**: Contiene las clases que representan los datos del dominio (entidades) y la lógica de acceso a la base de datos MongoDB.
*   **Vista (`proyectofinal.view`)**: Contiene los elementos de la interfaz gráfica desarrollados en **Java Swing** con el Look and Feel **FlatLaf**. No procesa lógica de negocio; solo captura interacciones del usuario y dibuja los datos en pantalla.
*   **Controlador (`proyectofinal.controller`)**: Actúa como intermediario. Recibe los eventos de la Vista, realiza validaciones de negocio, invoca a los DAOs para persistir información y delega los resultados de vuelta a la Vista para su visualización.

---

## 📂 2. Estructura de Paquetes y Clases

El código fuente está estructurado de forma modular en los siguientes paquetes:

```
src/proyectofinal/
├── ProyectoFinal.java     # Punto de entrada de la aplicación
├── exceptions/            # Excepciones personalizadas para el control de errores
├── model/                 # Entidades y clases de dominio (OOP: Herencia y Encapsulamiento)
├── factory/               # Fábrica para la creación de objetos Persona
├── dao/                   # Capa de datos (Singleton de conexión y patrón DAO)
├── util/                  # Utilidades (Validación y Generador de reportes PDF)
├── controller/            # Controlador que coordina el flujo de datos
└── view/                  # Vistas Swing e interfaces gráficas
```

---

## 🧬 3. Clases de Modelo y Conceptos POO Aplicados

### A. Encapsulamiento
Todos los atributos de las entidades son declarados `private` y se exponen controladamente mediante métodos públicos `get` y `set`.

### B. Herencia y Polimorfismo
Se modeló una estructura jerárquica para las personas del sistema:

```mermaid
classDiagram
    class Persona {
        <<Abstract>>
        -String cedula
        -String nombre
        -String apellido
        -String email
        -String telefono
        +getDetalles()* String
    }
    class Estudiante {
        -String fechaNacimiento
        +getDetalles() String
    }
    class Docente {
        -String especialidad
        +getDetalles() String
    }
    Persona <|-- Estudiante
    Persona <|-- Docente
```

1.  **Clase Abstracta `Persona`**: Define la estructura común de los usuarios en el sistema.
    *   **Atributos**: `cedula`, `nombre`, `apellido`, `email`, `telefono`.
    *   **Constructor**: Inicializa todos los atributos comunes.
    *   **Polimorfismo**: Define el método abstracto `public abstract String getDetalles();`.
2.  **Clase `Estudiante`**:
    *   **Atributo propio**: `fechaNacimiento` (String AAAA-MM-DD).
    *   **Constructor**: Invoca al constructor padre mediante `super(cedula, nombre, apellido, email, telefono)` e inicializa su atributo propio.
    *   **Polimorfismo**: Sobrescribe (`@Override`) el método `getDetalles()` retornando la información del estudiante.
3.  **Clase `Docente`**:
    *   **Atributo propio**: `especialidad` (String).
    *   **Constructor**: Invoca al constructor de `Persona` usando `super(...)` e inicializa la especialidad.
    *   **Polimorfismo**: Sobrescribe (`@Override`) `getDetalles()` detallando los datos del profesor.

### C. Otras Entidades
*   **`Asignatura`**: Modela las materias académicas. Atributos: `codigo`, `nombre`, `creditos` (int), y `docenteCedula` (relación de asociación con un docente).
*   **`Matricula`**: Modela el registro académico de un alumno en un periodo. Atributos: `id` (autogenerado por MongoDB), `estudianteCedula` (relación de agregación con estudiante), `periodo` (e.g. "Abril - Agosto 2026"), `fecha`, y `asignaturasCodigos` (lista de códigos de asignaturas que cursa).

---

## 🛠️ 4. Patrones de Diseño Utilizados

### A. Patrón Singleton (`MongoDBConnection`)
Garantiza que exista **una única instancia** de la conexión a la base de datos MongoDB durante todo el ciclo de vida de la aplicación, evitando la sobrecarga de conexiones.
*   **Estructura**:
    *   Atributo privado estático: `private static MongoDBConnection instance;`
    *   Constructor privado: `private MongoDBConnection() { ... }` (nadie fuera de la clase puede instanciarla).
    *   Método de acceso controlado público estático y sincronizado: `public static synchronized MongoDBConnection getInstance()` que inicializa la clase una única vez.

### B. Patrón DAO (Data Access Object)
Separa por completo la lógica de negocio de los mecanismos de almacenamiento. Permite que el sistema pueda cambiar de base de datos (e.g., de MongoDB a SQL o un archivo de texto) sin cambiar el código del controlador.
*   **Interfaz Genérica `DAO<T>`**:
    ```java
    public interface DAO<T> {
        void guardar(T t) throws DatabaseException;
        T obtener(String id) throws DatabaseException;
        void actualizar(T t) throws DatabaseException;
        void eliminar(String id) throws DatabaseException;
        List<T> obtenerTodos() throws DatabaseException;
    }
    ```
*   **Implementaciones (`EstudianteDAOImpl`, `DocenteDAOImpl`, etc.)**: Implementan la interfaz y definen la interacción con las colecciones de MongoDB (`insertOne`, `find`, `replaceOne`, `deleteOne`).

### C. Patrón Factory (`PersonaFactory`)
Provee una interfaz para crear objetos de una superclase, pero permite a las subclases alterar el tipo de objetos que se crearán.
*   **Método**: `public static Persona crearPersona(String tipo, ...)`
*   **Funcionamiento**: Si el parámetro `tipo` es `"estudiante"`, retorna una instancia de `Estudiante`. Si es `"docente"`, retorna una instancia de `Docente`. Evita que el cliente conozca las clases hijas directamente al crearlas.

---

## ⚠️ 5. Manejo de Excepciones Personalizadas

Se creó una jerarquía de excepciones para controlar de forma fina y robusta los flujos alternativos o erróneos del sistema:

*   **`AcademicoException`** (Clase Base): Extiende de `Exception` (Checked Exception).
*   **`ValidationException`**: Lanzada cuando los campos de texto no cumplen con el formato requerido o están vacíos.
*   **`DatabaseException`**: Lanzada cuando ocurre un error en la comunicación, inserción o consulta con el servidor de MongoDB.
*   **`EntityNotFoundException`**: Lanzada cuando se busca un registro (como una cédula) que no existe en el sistema.

---

## 📝 6. Validación de Datos (`DataValidator`)

El sistema realiza validaciones estrictas antes de persistir cualquier registro:
1.  **Validación de Cédula Ecuatoriana (Módulo 10)**:
    *   Verifica longitud (exactamente 10 dígitos).
    *   Valida los códigos de provincia (primeros dos dígitos entre 01 y 24, o 30).
    *   Valida el tercer dígito (debe ser menor a 6).
    *   Aplica el algoritmo de suma ponderada (coeficientes `2, 1, 2, 1, 2, 1, 2, 1, 2`) con resta de 9 si el producto es mayor o igual a 10. Evalúa que el residuo coincida con el décimo dígito verificador.
2.  **Validación de Email**: Verifica el formato estándar utilizando expresiones regulares (`Pattern`).
3.  **Campos vacíos y enteros**: Asegura la integridad del formato de datos.

---

## 📊 7. Persistencia de Datos (MongoDB)

MongoDB es una base de datos NoSQL orientada a documentos. Mapeamos las clases de Java a documentos BSON (`org.bson.Document`) de la siguiente manera:

*   **Colección `estudiantes`**:
    ```json
    {
      "cedula": "1724567890",
      "nombre": "Juan",
      "apellido": "Perez",
      "email": "juan.perez@espe.edu.ec",
      "telefono": "0998765432",
      "fechaNacimiento": "2002-05-15"
    }
    ```
*   **Colección `docentes`**: Almacena los docentes con su especialidad.
*   **Colección `asignaturas`**: Relaciona a las materias con el docente asignado mediante el atributo `docenteCedula`.
*   **Colección `matriculas`**: Relaciona un estudiante con múltiples asignaturas mediante un array de códigos:
    ```json
    {
      "_id": {"$oid": "64bcde12f3421..."},
      "estudianteCedula": "1724567890",
      "periodo": "Abril - Agosto 2026",
      "fecha": "29/06/2026",
      "asignaturasCodigos": ["POO-01", "BDD-01"]
    }
    ```

---

## 📄 8. Generación de Reportes PDF (`PDFReportGenerator`)

Utilizando la librería **iText 2.1.7**, el sistema construye dinámicamente archivos PDF con formato institucional:
*   **Estructura Visual**: Agrega cabecera centrada de la universidad, separadores, fecha y hora de generación, tablas estilizadas con colores específicos (azul marino para cabeceras y celdas alternadas grises/blancas para mejor legibilidad).
*   **Reportes Generados**:
    1.  **Historial Académico**: Muestra los datos del estudiante matriculado y la lista de sus asignaturas inscritas con la sumatoria de créditos.
    2.  **Listado de Estudiantes por Asignatura**: Muestra la lista de alumnos enrolados en una materia en particular.
    3.  **Listado de Asignaturas por Docente**: Muestra el catálogo de materias asignadas a un docente.

---

## 🔄 9. Flujo de Ejecución Detallado (Paso a Paso)

Para explicarle al docente evaluador cómo funciona el sistema de extremo a extremo, este es el flujo que ocurre cuando el usuario hace clic en **"Registrar"** en el panel de estudiantes:

```mermaid
sequenceDiagram
    autonumber
    actor Usuario
    participant V as Vista (EstudiantesPanel)
    participant C as Controlador (AcademicoController)
    participant VAL as Validador (DataValidator)
    participant F as Fábrica (PersonaFactory)
    participant DAO as DAO (EstudianteDAOImpl)
    participant DB as MongoDB (Colección estudiantes)

    Usuario->>V: Ingresa datos y hace clic en "Registrar"
    V->>C: registrarEstudiante(cedula, nombre, apellido, email, telefono, fechaNacimiento)
    C->>VAL: validarCedulaEcuatoriana(cedula)
    C->>VAL: validarEmail(email)
    VAL-->>C: Validación exitosa
    C->>F: crearPersona("estudiante", cedula, nombre, apellido, email, telefono, fechaNacimiento)
    F-->>C: Retorna instancia de Estudiante (Persona)
    C->>DAO: guardar(estudiante)
    DAO->>DAO: Buscar si la cédula ya existe
    DAO->>DB: insertOne(Document)
    DB-->>DAO: Confirmación de inserción
    DAO-->>C: Operación exitosa
    C-->>V: Retorna control
    V->>Usuario: Muestra diálogo "Estudiante registrado exitosamente" y actualiza la tabla
```

### ¿Qué pasa si hay un error (ej. Cédula inválida)?
1.  En el **Paso 3**, `DataValidator` detecta que la cédula falló el algoritmo de módulo 10.
2.  Lanza una `ValidationException` con el mensaje descriptivo del error.
3.  El **Controlador** no continúa la ejecución hacia la fábrica ni el DAO. Deja propagar la excepción.
4.  La **Vista** captura el error en un bloque `try-catch` y lo muestra al usuario en un panel gráfico amigable: `JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);`.

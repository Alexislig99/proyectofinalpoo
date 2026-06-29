# Sistema de Gestión Académica - ESPE

Este es un proyecto final de **Programación Orientada a Objetos** para la carrera de Ciencias de la Computación / Software de la **Universidad de las Fuerzas Armadas - ESPE**.

Consiste en un sistema de escritorio para la administración de estudiantes, docentes, asignaturas y el proceso de matrículas, estructurado bajo el patrón de diseño **Modelo-Vista-Controlador (MVC)**, con almacenamiento NoSQL mediante **MongoDB** y generación de reportes en formato **PDF**.

---

## 🛠️ Tecnologías y Librerías Utilizadas
* **Lenguaje**: Java
* **Base de Datos**: MongoDB (NoSQL)
* **Interfaz Gráfica**: Java Swing + Look & Feel **FlatLaf (Flat Dark)** para un diseño oscuro premium.
* **Generación de PDFs**: **iText 2.1.7** para maquetación tabular y reportes institucionales.

---

## 📂 Estructura del Código
El código está organizado de manera modular en los siguientes paquetes bajo `src/proyectofinal/`:
* `exceptions`: Definición de excepciones personalizadas de negocio y base de datos.
* `model`: Clases de dominio (`Persona` clase abstracta, `Estudiante` y `Docente` herencia y polimorfismo, `Asignatura` y `Matricula`).
* `factory`: Implementación del patrón de diseño **Factory** (`PersonaFactory`).
* `dao`: Implementación del patrón **DAO** e interfaz genérica junto con un patrón **Singleton** para la gestión segura de conexión única a MongoDB.
* `util`: Validaciones (como el algoritmo de validación de cédulas ecuatorianas de módulo 10) y el generador de reportes PDF.
* `controller`: Controlador principal (`AcademicoController`) que interactúa entre la interfaz de usuario y la persistencia de datos.
* `view`: Marcos y paneles interactivos del sistema desarrollados en Swing.

---

## 🚀 Requisitos para Ejecutar
1. Instalar y tener en funcionamiento **MongoDB** de forma local en `localhost:27017`.
2. Utilizar un IDE como **NetBeans** (versión con soporte para JDK actual).
3. Abrir la carpeta del proyecto en NetBeans y presionar **Run Project** (F6). Las librerías necesarias ya vienen integradas en la carpeta `lib/` del proyecto.

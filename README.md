# Taller Mecánico

Examen de Acceso a Datos: gestión de clientes y citas de un taller mecánico.

## Servicios

- **Ficheros**: lectura de `clientes.json` y generación de la agenda de un día.
- **JDBC**: importación de clientes, registro de citas y facturación por cliente.
- **Hibernate**: alta de cliente con citas, ficha completa, mover cita y citas caras.

## Requisitos

- Java 27 y Maven.
- MySQL en `localhost:3307`.

## Ejecución

1. Crear la base de datos ejecutando `src/main/resources/taller_clientes.sql` en MySQL.
2. Definir las variables de entorno `USER` y `PASSWORD` con el usuario y la contraseña de MySQL
   (en IntelliJ: Run > Edit Configurations > Environment variables).
3. Ejecutar la clase `org.example.Main`, que prueba en orden las historias H1 a H9 partiendo de la base de datos vacía.
4. La agenda de H2 se genera en la raíz del proyecto como `agenda_AAAA-MM-DD.txt`.

# Calli — Sistema de Gestión Inmobiliaria

Aplicación de escritorio desarrollada en **Java (Swing)** con conexión a **MySQL/MariaDB (JDBC)** y arquitectura **MVC**, orientada a la publicación, búsqueda y administración de viviendas en venta o renta, así como al envío y consulta de ofertas entre usuarios.

## Funcionalidades

- **Registro e inicio de sesión por roles:**
  - Soporte para los perfiles **Arrendador**, **Arrendatario** y **Administrador**.
  - Validación de contraseña en registro (mínimo 8 caracteres, al menos una mayúscula y un número).
- **Catálogo y búsqueda de viviendas:**
  - Visualización de propiedades en tarjetas (`PanelCardVivienda`) con filtros por tipo de operación (*Todas*, *Venta*, *Renta*) y búsqueda por dirección.
  - Vista detallada de cada inmueble (`FrmDetalleVivienda`) con datos del propietario y características (colonia, código postal, precio, m², habitaciones, baños y tipo de propiedad).
- **Gestión de propiedades y ofertas:**
  - Alta, edición y eliminación de viviendas propias (`FrmCuestionarioVivienda`, `FrmMiPerfil`).
  - Envío de ofertas sobre propiedades y consulta de ofertas recibidas/realizadas (`FrmCrearOferta`, `FrmVerOfertas`).
- **Panel de administración:**
  - Administración CRUD de usuarios (`FrmGestionUsuario`) y viviendas (`FrmGestionVivienda`) desde `FrmPerfilAdmin`.

## Tecnologías utilizadas

- **Lenguaje e interfaz:** Java (JDK 17+), Java Swing
- **Base de datos:** MySQL / MariaDB mediante JDBC (`mysql-connector-j`)
- **Arquitectura:** MVC (`modelo`, `vista`, `controlador`, `conexion`) con consultas preparadas (`PreparedStatement`)
- **IDE original:** Apache NetBeans (proyecto Ant)

## Estructura del proyecto

```text
Calli/
├── src/
│   ├── main/           # Punto de entrada (Main.java)
│   ├── conexion/       # Conexión JDBC (conexionDB.java)
│   ├── modelo/         # Entidades y acceso a BD (usuario, Vivienda, Oferta)
│   ├── controlador/    # Controladores de vistas y flujos MVC
│   ├── vista/          # Formularios y paneles Swing (.java y .form)
│   └── imagenes/       # Recursos gráficos de propiedades e íconos
├── sql/
│   └── schema.sql      # Esquema base de la BD InmobiliariaCalli
├── build.xml           # Script Ant (NetBeans)
└── nbproject/          # Configuración de proyecto NetBeans
```

## Instalación y ejecución local

### 1. Requisitos previos
- **JDK 17 o superior**.
- **MySQL** o **MariaDB** (por ejemplo, XAMPP o instalación local).
- Driver JDBC **MySQL Connector/J** (`mysql-connector-j.jar`).

### 2. Base de datos
Importa el script [sql/schema.sql](sql/schema.sql) en tu servidor MySQL/MariaDB:

```bash
mysql -u root -p < sql/schema.sql
```

Esto crea la base de datos `InmobiliariaCalli` y las tablas `usuario`, `tipo_publicacion` (`Venta`/`Renta`), `vivienda` y `oferta`.

### 3. Configurar conexión (opcional)
Por defecto, `conexionDB.java` conecta a `jdbc:mysql://localhost:3306/InmobiliariaCalli` con usuario `root` y contraseña vacía. Si usas otras credenciales, puedes definir las variables de entorno:

```bash
export DB_URL="jdbc:mysql://localhost:3306/InmobiliariaCalli"
export DB_USER="tu_usuario"
export DB_PASS="tu_contrasena"
```

### 4. Compilar y ejecutar
Descarga `mysql-connector-j.jar` y colócalo en `lib/mysql-connector-j.jar` (o agrégalo en las librerías de NetBeans):

```bash
mkdir -p build/classes
javac -d build/classes $(find src -name "*.java")
cp -r src/imagenes build/classes/
cp src/vista/*.png build/classes/vista/
java -cp build/classes:lib/mysql-connector-j.jar main.Main
```

*(En Windows usa `;` en lugar de `:` en `-cp`).*

## Mejoras pendientes conocidas

- Almacenar las contraseñas de usuarios con hash seguro (como BCrypt) en lugar de texto plano en MySQL.
- Extraer las credenciales de conexión a un archivo `.properties` local ignorado por Git.

## Mi participación

Proyecto desarrollado en equipo, en el que participé principalmente en el desarrollo del código en Java (lógica de negocio, controladores y conexión con la base de datos).

# MGMotor - Sistema de Gestión Integral "Concesionaria Oficial MG Motor"

Aplicación de escritorio JavaFX (MVC) con persistencia en MySQL mediante el patrón DAO/Repository y JDBC (`PreparedStatement`).
Proyecto **Maven** para **Apache NetBeans** + **Scene Builder**. Especificación completa en `docs/`.

## Requisitos
- JDK 17 o superior (JavaFX 21 se descarga automáticamente vía Maven)
- Apache NetBeans (con soporte Maven)
- MySQL 8.x
- Scene Builder (opcional, para editar las vistas `.fxml`)

## Puesta en marcha

### 1. Base de datos
Ejecutar en MySQL, **en este orden** (por ejemplo desde MySQL Workbench):

1. `sql/01_crear_base_y_usuario.sql` - crea `mg_motor_db` y el usuario `mg_admin` (usar un usuario administrador, ej. `root`)
2. `sql/02_ddl_mg_motor_mysql.sql` - crea las tablas `TIPO_VEHICULO`, `VEHICULO`, `CLIENTE`, `VENTA`
3. `sql/03_datos_ejemplo.sql` - *(opcional)* inventario y clientes de prueba

La conexión admite variables de entorno para no tener que editar el código:
- `MG_DB_URL` (por defecto `jdbc:mysql://localhost:3306/mg_motor_db?useSSL=false&serverTimezone=UTC`)
- `MG_DB_USER` (por defecto `mg_admin`)
- `MG_DB_PASSWORD` (por defecto `AdminPass2025*`)

Si usas otro usuario/clave o puerto, configura esas variables antes de ejecutar la aplicación.

### 2. Abrir en NetBeans
`File > Open Project...` y seleccionar la carpeta `MGMotor` (se reconoce como proyecto Maven).
Esperar a que Maven descargue las dependencias (JavaFX y MySQL Connector/J) y luego `Run Project (F6)`.
Clase principal: `cl.duoc.mgmotor.Launcher`.

> También funciona desde consola: `mvn javafx:run`

### 3. Scene Builder con NetBeans
1. `Tools > Options > Java > JavaFX` y escribir la ruta de **Scene Builder Home**.
2. En `src/main/resources/cl/duoc/mgmotor/view/`, clic derecho sobre un `.fxml` y **Open** (se abre en Scene Builder).
3. Si agregas controles nuevos, usa el mismo `fx:id` que declares con `@FXML` en el controlador.

## Estructura
```
src/main/java/cl/duoc/mgmotor/
  Launcher.java, App.java        Arranque de la aplicación
  model/        Cotizable, VehiculoMG (abstracta), AutoSedanHatchback, SuvMG, VehiculoElectricoMG,
                EstadoVehiculo, ClienteMG, VentaMG
  exception/    VehiculoNoDisponibleException, RutInvalidoException
  util/         ValidadorIdentificadores, ReglasNegocioMG (R2, R3), Formato (CLP), Alertas
  database/     DatabaseConnection
  dao/          IVehiculoDAO/IClienteDAO/IVentaDAO + implementaciones JDBC
  repository/   VehiculoRepository, ClienteRepository, VentaRepository
  controller/   InventarioController, FormularioVehiculoController,
                FormularioVentaController, CotizacionController
src/main/resources/cl/duoc/mgmotor/view/
  InventarioView.fxml, FormularioVehiculoView.fxml, FormularioVentaView.fxml, CotizacionView.fxml
sql/            Scripts de base de datos
docs/           Especificación técnica (PDF), diagrama MER (PNG y Mermaid)
```

## Reglas de negocio implementadas
- **Precio final polimórfico**: Sedán/Hatchback (-$600.000 automático / -$400.000 manual), SUV (+4% AWD / +2,5% 4x2 y -$300.000), Eléctrico (-$1.500.000 si batería >= 60 kWh / -$1.000.000 si es menor).
- **Estados**: `DISPONIBLE -> RESERVADO -> VENDIDO` (secuencia obligatoria; error si ya está vendido).
- **R2**: máximo 3 vehículos por cliente. **R3**: topes en sala (Sedán/Hatchback 15, SUV 12, EV 8).
- **Formatos**: código interno `^MG-\d{3}$`, VIN ISO 3779 (17 caracteres, sin I, O, Q), RUT `^\d{7,8}-[0-9kK]$`.
- **Cuotas**: sistema francés a 1,25% mensual, con y sin pie inicial (por defecto 20%).
- **Persistencia**: 100% en MySQL; el registro de una venta es **transaccional** (cliente + venta + estado del vehículo, todo o nada).

## Control de versiones (Git)
El `.gitignore` ya excluye `target/`, `build/`, `bin/`, `.idea/` y `.classpath`. La carpeta `.git` no se incluye en esta versión del ZIP; debe agregarse después de inicializar el repositorio y antes de la entrega final.

```
git init
git config user.name  "Tu Nombre"
git config user.email "tu.correo@..."
git add .
git commit -m "feat: proyecto base MG Motor (modelo, DAO, vistas JavaFX)"
```
Cada integrante debe hacer commits pequeños y descriptivos desde su propia cuenta.

## Entregables
Código fuente + historial `.git` (pendiente de incorporar por el equipo) + scripts SQL (`sql/`) + MER (`docs/MER_MGMotor.png`) + especificación (`docs/`).


## Cambios de revisión
- Los atributos de la clase abstracta `VehiculoMG` ahora son privados; las clases derivadas acceden al precio base mediante su getter.
- El historial de ventas reconstruye el monto final desde `VENTA.monto_final`, sin recalcularlo con las reglas de precios actuales.
- La actualización del estado del vehículo durante el registro de venta evita actualizar una unidad que ya figure como vendida.
- La conexión permite configurar URL, usuario y contraseña mediante variables de entorno.

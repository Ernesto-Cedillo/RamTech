# RamTech
Proyecto Android colaborativo RamTech

## Integrante 1 — Base de datos y datos del tipo de cambio

Integración de Leonardo (`leonardocovarrubias547-eng`), basada en el proyecto original RAMTECH. Los archivos están en `RamTechApp/app/src/main/java/com/example/ramtech/data/` y conservan comentarios que identifican cada sección.

- `Producto.kt`, `ItemCarrito.kt` y `Venta.kt`: tablas y funciones compartidas de categorías, condiciones y moneda.
- `ProductoDAO.kt`, `CarritoDAO.kt` y `VentaDAO.kt`: consultas de productos, carrito y ventas.
- `AppDatabase.kt`: base local `punto_venta_db`, versión 3, con migraciones 1 → 2 → 3.
- `TipoCambioRepository.kt`: consulta USD → MXN y conserva la última tasa en preferencias locales.
- `Usuario.kt` y `UsuarioDAO.kt`: definiciones de soporte del integrante 2, copiadas del original porque `AppDatabase` las necesita. No incluyen su lógica ni sus pantallas de autenticación.

Se adaptó el paquete original a `com.example.ramtech`. Los valores predeterminados SQL de condición y características coinciden con la migración, y el descuento de existencias rechaza cantidades cero o negativas. KSP se actualizó a 2.3.14 para generar el código de Room con la configuración Android del proyecto.

Las pruebas `AppDatabaseTest.kt`, en `app/src/androidTest/java/com/example/ramtech/data/`, verifican operaciones de productos, persistencia del carrito, historial, descuentos de stock, migraciones y recuperación del tipo de cambio guardado. Las 7 pruebas pasaron en un emulador usando una copia aislada de esta capa de datos. Esta validación no acredita la compilación ni el funcionamiento de las pantallas de otros integrantes.

Para ejecutarlas en el proyecto compartido, una vez incorporadas las dependencias de las otras secciones:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

La navegación, el catálogo y el carrito todavía requieren `ArmadorView`, `VentasView`, `ProductoRepository`, `ProductoViewModel` y `TipoCambioViewModel`; su implementación pertenece a las otras secciones. Esta entrega no reemplaza esas pantallas ni sus modelos de vista.

Se incorporaron a esta rama los cambios de `main` que agregan `CatalogoView`, `CarritoRepository`, `CarritoViewModel` y `LineaCarrito`. Los archivos de base de datos del integrante 1 se conservaron; los cambios nuevos no modificaban esos archivos.

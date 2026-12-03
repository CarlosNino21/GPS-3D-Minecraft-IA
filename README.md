# GPS 3D IA — Minecraft Java 1.21.1
## Entregable de avance
Integrantes: Carlos Alfredo Niño Martínez, Roberto Karlos Bustos Gomez, María Yuridia Quintero Maldonado y Eder Alejandro Romero Martínez.

Objetivo: calcular rutas tridimensionales entre origen y destino considerando relieve, distancia y riesgos del entorno. El proyecto utiliza Java 21, Fabric, Gradle y A*; incluye navegación local/global, mapa, HUD y asesor de IA.

## Ejecución en Windows (PowerShell)
Este paquete recupera los archivos textuales de la auditoría del 30/11/2026. No incluye binarios originales, Gradle Wrapper ni recursos gráficos no presentes en la auditoría. Para ejecutar, copiar estos archivos sobre una copia del proyecto original conservando sus recursos y wrapper. Desde la raíz:

```powershell
java -version
.\gradlew.bat build
.\gradlew.bat runClient
```

Alternativamente, con Gradle compatible instalado, usar `gradle build` y `gradle runClient`. Se requiere acceso a las dependencias de Fabric. La integración de IA puede requerir configuración local adicional según el código.

## Controles recuperados
F8: mostrar GPS; F9: origen; F10: destino; K: eliminar ruta; 7: mapa; F7: consultar IA (según código auditado).

## Validación pendiente
No se ha recompilado ni ejecutado esta reconstrucción. Verificar dependencias, recursos originales, trazado visual, actualización de ruta, conteo de pasos y funcionamiento del asesor IA antes de considerar el mod terminado. No se incluye JAR compilado ni capturas inventadas.

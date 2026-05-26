# 🛡️ Checklist de Calidad - LinguaLeap

Antes de subir tus cambios (Commit/Push) o de enviar un Pull Request, asegúrate de cumplir con estos puntos para evitar que el proyecto se rompa para el resto del equipo.

---

## 1. 🏗️ Integridad del Código
- [ ] **¿Compila el proyecto?** Ejecuta `Build > Rebuild Project` en Android Studio. Si hay texto en rojo en cualquier archivo, **no subas los cambios**.
- [ ] **¿Pasan los tests?** Abre la terminal y ejecuta `./gradlew test`. Todos los tests deben salir en verde (PASS).
- [ ] **¿Funciones existentes?** Si borraste o moviste una función en un ViewModel, verifica que ninguna pantalla (`Screen.kt`) la esté intentando llamar.

## 2. 🔗 Sincronización con Firebase
- [ ] **¿Cambiaste datos en AppData?** Si agregaste lecciones o preguntas, recuerda subir el número de `VERSION_ACTUAL_DATOS` en `DatabaseSyncManager.kt`.
- [ ] **¿Nombres de parámetros?** Verifica que los nombres de los argumentos en el ViewModel coincidan con los que se usan en la UI (ej: `country = ...` debe llamarse `country` en la función).

## 3. 🔑 Configuración Local
- [ ] **¿Archivo local.properties?** Asegúrate de tener tu `GEMINI_API_KEY` y la ruta de tu SDK correctamente configurada.
- [ ] **¿google-services.json?** Verifica que este archivo esté dentro de la carpeta `app/`.

## 4. 🚀 Flujo de Git
- [ ] **¿Hiciste Pull antes?** Asegúrate de haber hecho `git pull origin main` para no sobrescribir el trabajo de tus compañeros.
- [ ] **¿Mensaje claro?** ¿Tu commit describe qué arreglaste o qué función nueva agregaste?

---
> **Recuerda:** Un error detectado ahora es un dolor de cabeza menos para todo el equipo mañana. 🚀🔥

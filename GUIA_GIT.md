# Guía de Contribución - LinguaLeap 🚀

¡Hola equipo! Para mantener el proyecto organizado y evitar perder código, sigamos este flujo de trabajo para subir cambios.

---

## 🛠️ Configuración Inicial (IMPORTANTE)
Si acabas de descargar el proyecto y te sale el error **"SDK location not found"**, sigue estos pasos:

1. En la carpeta raíz del proyecto, crea un archivo llamado **`local.properties`**.
2. Dentro del archivo, pega las siguientes líneas (ajusta la ruta del SDK a la de tu PC):
   ```properties
   sdk.dir=C\:\\Users\\TU_USUARIO\\AppData\\Local\\Android\\Sdk
   GEMINI_API_KEY=PIDE_LA_CLAVE_AL_ADMIN
   ```
3. Asegúrate de pedir al administrador el archivo **`google-services.json`** y colócalo dentro de la carpeta `app/`.

---

## 1. Antes de empezar (Sincronizar)
Antes de escribir código nuevo, asegúrate de tener lo último que subieron tus compañeros:

```bash
git checkout main
git pull origin main
```

## 2. Crear una rama para tu tarea
**Nunca** trabajes directamente sobre `main`. Crea una rama con un nombre descriptivo:

```bash
# Ejemplo: git checkout -b feature/pantalla-perfil
git checkout -b nombre-de-tu-rama
```

## 3. Guardar tus cambios
Cuando termines tu parte, guarda tus cambios localmente:

```bash
git add .
git commit -m "Descripción clara (ej: fix: corregido error en login)"
```

## 4. Subir tus cambios al repositorio
Sube tu rama a GitHub:

```bash
git push origin nombre-de-tu-rama
```

## 5. Crear el Pull Request (PR)
1. Ve al repositorio en GitHub.
2. Haz clic en **"Compare & pull request"**.
3. Pide a un compañero que revise tus cambios antes de unirlos a `main`.

---

## 💡 Buenas Prácticas
- **Commits pequeños:** Es mejor hacer varios cambios pequeños que uno gigante.
- **Conventional Commits:** Usa prefijos como `feat:` para cosas nuevas, `fix:` para errores, y `docs:` para documentación.
- **No subir archivos privados:** El archivo `local.properties` y `google-services.json` nunca deben subirse al Git.

---
¡A darle con todo al código! 💻🔥

# Guía de Contribución - LinguaLeap 🚀

¡Hola equipo! Para mantener el proyecto organizado y evitar perder código, sigamos este flujo de trabajo para subir cambios.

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
# Ejemplo: git checkout -b fix/error-login
git checkout -b nombre-de-tu-rama
```

## 3. Guardar tus cambios
Cuando termines tu parte, guarda tus cambios localmente:

```bash
git add .
git commit -m "Descripción clara de lo que hiciste (ej: Agregada lógica de XP)"
```

## 4. Subir tus cambios al repositorio
Sube tu rama a GitHub:

```bash
git push origin nombre-de-tu-rama
```

## 5. Crear el Pull Request (PR)
1. Ve al repositorio en GitHub.
2. Verás un botón amarillo que dice **"Compare & pull request"**.
3. Haz clic en él, describe brevemente tus cambios y pide a alguien que los revise.
4. Una vez aprobado, se podrá unir (Merge) a la rama `main`.

---

## 💡 Buenas Prácticas
- **Commits pequeños:** Es mejor hacer 5 commits pequeños que uno gigante con 20 archivos cambiados.
- **Mensajes claros:** "Arreglado error en el botón de registro" es mejor que "Cambios" o "Update".
- **No subir archivos basura:** Asegúrate de que el `.gitignore` esté funcionando (no subas carpetas `.gradle`, `build/` o archivos `local.properties`).

---
¡A darle con todo al código! 💻🔥

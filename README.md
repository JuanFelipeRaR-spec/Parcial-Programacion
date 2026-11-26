# PaqueLibre — Variante 5 (Patrón State)

- **Estudiante:** Juan Felipe
- **Variante:** Variante 5 — Paquetería PaqueLibre (Patrón State)
- **Motor de base de datos:** SQLite (`paquelibre.db` mediante `sqlite-jdbc`, inicializado con `database/schema.sql`)

## Cómo ejecutar en Visual Studio Code
1. Abrir la carpeta del proyecto en Visual Studio Code.
2. Compilar y ejecutar usando el driver en `lib/sqlite-jdbc-3.46.1.3.jar`:
   ```powershell
   New-Item -ItemType Directory -Force -Path "out" | Out-Null
   Get-ChildItem -Path "src" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName } > fuentes.txt
   javac -cp "lib\sqlite-jdbc-3.46.1.3.jar" -d out @fuentes.txt
   Remove-Item fuentes.txt
   java -cp "out;lib\sqlite-jdbc-3.46.1.3.jar" com.paquelibre.Main
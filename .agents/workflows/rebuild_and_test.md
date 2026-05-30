---
name: Automatizador de Tareas y DB
description: Workflow para limpiar, compilar y ejecutar pruebas unitarias en el proyecto y levantar BD.
---

Este workflow ejecuta comandos en terminal para asegurar la calidad de la compilación y reconstruir el entorno.

1. Limpiar los archivos generados y pre-compilados
```bash
# Limpia target/ en Maven
// turbo
mvn clean
```

2. Compilar todo el proyecto validando que no haya errores de sintaxis
```bash
// turbo
mvn compile
```

3. Ejecutar la suite de pruebas unitarias
```bash
// turbo
mvn test
```

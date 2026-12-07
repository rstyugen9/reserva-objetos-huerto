# Flujo agéntico (trabajo asistido)

## Objetivo
Implementar en Java el patrón Object Pool para gestionar conexiones a la base de datos de Sabor del Huerto (recurso costoso de crear), con capacidad máxima, exclusión de uso y política de agotamiento documentada, y generar la documentación, los diagramas UML y la infografía.

## Entradas
- Descripción de la actividad y criterios de aceptación.
- Infografía de referencia de Object Pool.
- Contexto del proyecto personal Sabor del Huerto (consultas concurrentes a la base de datos).

## Pasos
1. Elegir el caso de uso: generar reportes con conexiones tomadas de una reserva.
2. Definir el recurso `ConexionBD` (creación costosa simulada y detección de uso simultáneo).
3. Implementar `ReservaConexiones` con `adquirir()`, `devolver()`, capacidad máxima, exclusión y política de agotamiento (esperar y luego lanzar `ReservaAgotadaException`).
4. Crear `ServicioReportes` (consumidor que devuelve la conexión en `finally`) y `Main` con la demostración: adquisición, agotamiento, devolución, reutilización, devolución inválida y 5 consumidores concurrentes.
5. Compilar y ejecutar para verificar la salida.
6. Redactar README.md (incluida la política de agotamiento), diagramas UML e infografía.
7. Revisión humana y subida al repositorio.

## Agentes o herramientas utilizadas
- **Claude (asistente de IA):** borrador del código, README, flujo, diagramas SVG e infografía.
- **JDK 21 (javac/java):** compilación y ejecución.
- **Git / repositorio remoto:** control de versiones y entrega.

## Archivos generados
`src/huerto/**` (código Java), `README.md`, `docs/flujo_agentico.md`, `docs/uml/diagrama_clases.svg`, `docs/uml/diagrama_secuencia.svg`, `docs/infografia_patron.png`.

## Validación humana
- El equipo leyó y comprendió cada clase antes de entregarla, en especial la sincronización de la reserva.
- Se compiló y ejecutó el programa varias veces y se comprobó que no hay conflictos de exclusividad y que nunca se crean más conexiones que la capacidad.
- Se verificó la política de agotamiento (espera y excepción) y la devolución inválida.
- Se revisó que los diagramas UML coincidan con el código y que la infografía refleje lo aprendido por el equipo.
- Se revisó que nombres, variables y mensajes estén en español.

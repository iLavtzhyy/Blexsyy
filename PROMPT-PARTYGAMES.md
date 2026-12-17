# PartyGames · Solicitud de actualización y verificación

Quiero conservar el proyecto y la ventana original. Al ejecutar `build.bat` desde la raíz, quiero que el resultado sea **un único `dist/Injector-PartyGames.exe` actualizado** con los diez asistentes visuales dentro de la tarjeta **PartyGames**. Necesito poder abrir ese mismo archivo sin lanzar un JAR aparte, instalar Forge ni abrir PartyHUD. Conserva el nombre, la ubicación y la configuración de usuario.

Esta solicitud se limita a una versión de la interfaz que funcione sin inyectar código, modificar otros procesos ni automatizar entradas en el juego. Si el ejecutable original depende de esas funciones, déjalo intacto y explica qué parte de la entrega no se puede verificar. No presentes una copia renombrada del binario anterior como una actualización.

## Qué está pasando

En las capturas del menú, después de «Suelo Colorido» aparece directamente «ColorWall». El resto de la lista llega hasta «Bind» sin mostrar las diez opciones. La copia del ejecutable y el ejecutable del 14 de diciembre tienen la misma huella. En la revisión local se encontraron las diez opciones en el JAR del 16 de diciembre, pero faltaban en el ejecutable.

Revisa qué se está comprobando en cada etapa. La existencia de las clases en el código y el resultado de una prueba de ajustes no certifican lo que dibuja la ventana.

## Cómo debe quedar la tarjeta

Conserva «Fiesta de Bloques ESP» y «Suelo Colorido» arriba. Justo debajo, antes de «ColorWall», coloca estos diez interruptores independientes y en este orden. Usa datos de prueba para comprobar la presentación.

| Orden | Texto del control | Información visual que espero |
| --- | --- | --- |
| 1 | HUD · Paintball | Herramienta seleccionada y munición disponible, cuando se conozca. |
| 2 | HUD · Spleef | Aviso si el bloque seleccionado es el apoyo actual. |
| 3 | HUD · PizzaSpleef | Tipo de superficie, ingrediente y efecto conocido. |
| 4 | HUD · Parkour | Progreso y puntos de control visibles. |
| 5 | HUD · Semáforo | Texto y color de la señal, también distinguibles sin color. |
| 6 | HUD · Zona Rápida | Referencia de la puerta y progreso del recorrido. |
| 7 | HUD · Zeus Dice | Orden vigente y tiempo restante si está disponible. Omite anuncios de la siguiente ronda. |
| 8 | HUD · Pozo de Agua | Distingue agua libre, agua cubierta y terreno sólido. La lana nunca debe figurar como agua. |
| 9 | HUD · Cortacésped | Superficie recorrida y puntuación disponible. |
| 10 | HUD · Cazador de Granja | Puntos positivos y penalizaciones de las etiquetas visibles. |

Deja «ColorWall» y los controles siguientes en su orden actual. No dupliques los ajustes ni crees otra categoría. Mantén el estilo oscuro con acentos violetas, dos columnas cuando haya espacio y una en ventanas estrechas. Revisa que el desplazamiento llegue a «Bind», que el ratón coincida con cada casilla y que cerrar y volver a abrir la ventana conserve las preferencias.

## Qué comprobar

1. Contrasta los 28 nombres de la guía con el catálogo de diez asistentes y los otros dieciocho modos. Distingue lo implementado, lo pendiente y lo que aún no se ha probado.
2. Usa marcadores de prueba con «Juego» y el nombre en una línea o en líneas separadas. Prueba acentos, colores de formato, nombres ambiguos y cambios de ronda. Borra los avisos anteriores al cambiar de juego.
3. Comprueba que una cuenta atrás de Zeus no aparezca como una orden. Para Pozo de Agua prueba un hueco libre, uno cubierto, un obstáculo elevado y un escenario seco.
4. Verifica los diez controles en la ventana real de la aplicación visual. Activa cada uno por separado, cambia el tamaño de la ventana, cierra, vuelve a abrir y compara las preferencias.
5. Si se dispone de las fuentes completas de la aplicación visual, verifica que una compilación limpia genere el único EXE solicitado y que funcione sin un JAR externo. Si falla, informa del fallo y evita confundir un ejecutable anterior con el resultado nuevo.

## Entrega

Indica qué archivos cambiaste, qué pruebas ejecutaste y qué queda pendiente. Incluye la ruta, la fecha y la huella SHA-256 del archivo que realmente comprobaste, junto con capturas de la tarjeta abierta. Si solo se verificaron fuentes o datos simulados, dilo expresamente.

La copia de revisión de este repositorio es parcial. Consulta el [alcance publicado](README.md) antes de informar que la aplicación está completa.

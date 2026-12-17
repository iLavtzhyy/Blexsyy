# PartyGames · Auditoría del menú Java

17 de diciembre de 2026

Extracto del informe local para revisión de la interfaz. Las posiciones y resultados históricos que siguen corresponden a las pruebas descritas en ese informe. El repositorio conserva una selección del código. La comprobación de los ajustes en memoria no acredita que se hayan dibujado en pantalla.

## Una tarjeta, 51 ajustes

ModuleManager.java:132 registra PartyGamesModule. Su constructor conserva la categoría FARM. La comparación de ambos constructores con javap confirmó que los 23 ajustes previos mantienen su orden relativo. PartyGamesModule.java:104–157 crea una sola matriz de BooleanSetting. Las líneas 124–133 registran los diez primeros y el bucle posterior a Logs empieza en el índice 10.

Posiciones desde 1 en getSettings(), sin contar el interruptor general ni el atajo de teclado. La columna derecha contiene las claves completas que se usan en la configuración.

| Posición | Nombre |
|---:|---|
| 1 | Fiesta de Bloques ESP |
| 2 | Suelo Colorido |
| 3 | HUD · Paintball |
| 4 | HUD · Spleef |
| 5 | HUD · PizzaSpleef |
| 6 | HUD · Parkour |
| 7 | HUD · Semáforo |
| 8 | HUD · Zona Rápida |
| 9 | HUD · Zeus Dice |
| 10 | HUD · Pozo de Agua |
| 11 | HUD · Cortacésped |
| 12 | HUD · Cazador de Granja |
| 13 | ColorWall |
| 14 | Puzzle |
| 15 | Cookie |
| 16 | Cookie Speed |
| 17 | AutoCart |
| 18 | Cart ESP |
| 19 | GlassBridge |
| 20 | SnowGun |
| 21 | Snow CPS |
| 22 | Aim Speed |
| 23 | Click Delay |
| 24 | Puzzle Speed |
| 25 | SheepShear |
| 26 | Sheep Mode |
| 27 | Sheep ESP |
| 28 | ChickenShot |
| 29 | Min Charge |
| 30 | FreeFall |
| 31 | Fall Path |
| 32 | MineBlink |
| 33 | Logs |
| 34 | HUD · Todos contra Todos |
| 35 | HUD · OITC |
| 36 | HUD · QuakeCraft |
| 37 | HUD · Guerra de Nieve |
| 38 | HUD · TNT Tag |
| 39 | HUD · Caída Libre |
| 40 | HUD · Escapa del Laboratorio |
| 41 | HUD · Zona de Minas |
| 42 | HUD · Cristales Falsos |
| 43 | HUD · Sillas |
| 44 | HUD · Fiesta de Bloques |
| 45 | HUD · Juego de la Galleta |
| 46 | HUD · Fiebre por Rompecabezas |
| 47 | HUD · Minero |
| 48 | HUD · Suelo Colorido |
| 49 | HUD · Muro de Colores |
| 50 | HUD · Cazador de Pollos |
| 51 | HUD · Pastor de Ovejas |

DestroyGui.java:201,353–356 recorre los ajustes en orden. Las líneas 637–640, 757–763 y 878 usan la casilla, la marca y la acción de alternar originales. ClickGui.java:183–187 selecciona este diseño según InterfaceModule.useDestroy(). El estilo Classic sigue otra ruta. Se conservan SmoothFont, los recursos y el color de acento configurado. No se comprobó el aspecto exacto, la legibilidad o el desplazamiento dentro del juego.

Los 28 controles son visibles, independientes y activos inicialmente. La tarjeta se construye cerrada y el módulo desactivado. Esos valores son los de una instancia nueva. ConfigSerializer guarda cada booleano por su nombre completo, incluido el prefijo HUD · y los acentos. Al aplicar un perfil omite las claves ausentes, conservando el estado que tenga el ajuste en ese momento. Las preferencias del usuario no se abrieron ni se modificaron.

En una comprobación aislada de esta revisión se verificaron el orden de las filas, los nombres de los 28 ajustes HUD y la independencia de los diez principales. La prueba usó el constructor y las clases de ajustes sin iniciar el cliente.

## Registro de la tarjeta original

Extracto de las declaraciones del menú en PartyGamesModule.java. Incluye la creación de las claves y el orden del constructor. Las condiciones de visibilidad de algunos ajustes cambian la numeración de las filas que ve el usuario.

```java
    private static BooleanSetting[] createHudSettings() {
        // The saved configuration uses the full label as its key.
        BooleanSetting[] settings = new BooleanSetting[RoundVisuals.NAMES.length];
        for (int i = 0; i < settings.length; i++) {
            settings[i] = new BooleanSetting("HUD · " + RoundVisuals.NAMES[i], true);
        }
        return settings;
    }

    public PartyGamesModule() {
        super("PartyGames", ModuleCategory.FARM);
        this.registerSetting(this.blockParty);
        this.registerSetting(this.floorPaint);
        this.registerSetting(this.hudModes[RoundVisuals.PAINTBALL]);
        this.registerSetting(this.hudModes[RoundVisuals.SPLEEF]);
        this.registerSetting(this.hudModes[RoundVisuals.PIZZA_SPLEEF]);
        this.registerSetting(this.hudModes[RoundVisuals.PARKOUR]);
        this.registerSetting(this.hudModes[RoundVisuals.SEMAFORO]);
        this.registerSetting(this.hudModes[RoundVisuals.ZONA_RAPIDA]);
        this.registerSetting(this.hudModes[RoundVisuals.ZEUS_DICE]);
        this.registerSetting(this.hudModes[RoundVisuals.POZO_DE_AGUA]);
        this.registerSetting(this.hudModes[RoundVisuals.CORTACESPED]);
        this.registerSetting(this.hudModes[RoundVisuals.CAZADOR_DE_GRANJA]);
        this.registerSetting(this.colorWall);
        this.registerSetting(this.puzzle);
        this.registerSetting(this.cookie);
        this.registerSetting(this.cookieSpeed.visibleWhen(this.cookie));
        this.registerSetting(this.autoCart);
        this.registerSetting(this.cartEsp);
        this.registerSetting(this.glassBridge);
        this.registerSetting(this.snowGun);
        this.registerSetting(this.snowCps.visibleWhen(this.snowGun));
        this.registerSetting(this.aimSpeed);
        this.registerSetting(this.clickDelay);
        this.registerSetting(this.puzzleSpeed.visibleWhen(this.puzzle));
        this.registerSetting(this.sheepShear);
        this.registerSetting(this.sheepMode.visibleWhen(this.sheepShear));
        this.registerSetting(this.sheepEsp.visibleWhen(this.sheepShear));
        this.registerSetting(this.chickenShot);
        this.registerSetting(this.chickenCharge.visibleWhen(this.chickenShot));
        this.registerSetting(this.freeFall);
        this.registerSetting(this.fallPath.visibleWhen(this.freeFall));
        this.registerSetting(this.mineBlink);
        this.registerSetting(this.logs);
        for (int i = RoundVisuals.primaryCount(); i < this.hudModes.length; i++) {
            this.registerSetting(this.hudModes[i]);
        }
    }
```

## Verificación individual de los diez controles

**Distribución pendiente.** La huella del EXE del 14 de diciembre coincide con la de su [verificación histórica](dist/exe-verification.txt). No se generó un nuevo ejecutable ni se probó el juego.

Según la auditoría local, la prueba histórica utilizó el archivo Java completo del 17 de diciembre con SHA-256 669D28ED26089E37C1A237226D9864993ACF74CC6532430ADBAEC4D1EA107965. Cada caso arrancó en una JVM nueva. La prueba comprobó el nombre de la tarjeta, posición, visibilidad declarada, clave completa, estado inicial, identificación con dos marcadores sintéticos, desactivación y reactivación. En cada cambio se compararon los otros 50 valores y se reaplicó el valor JSON a una segunda instancia. Los 20 procesos devolvieron 0. Las columnas Java solo califican estas pruebas aisladas.

| Fila | Control | Java 8 | Java 11 | Función pendiente de verificar en partida |
|---:|---|---|---|---|
| 3 | Paintball | Pasa | Pasa | Reconocer la azada y al jugador en la mira. |
| 4 | Spleef | Pasa | Pasa | Reconocer la pala, el bloque señalado y el apoyo bajo los pies. |
| 5 | PizzaSpleef | Pasa | Pasa | Reconocer el pico y avisar al apuntar al apoyo. |
| 6 | Parkour | Pasa | Pasa | Mostrar dirección y distancia a un posible apoyo delantero. |
| 7 | Semáforo | Pasa | Pasa | Interpretar el color del objeto en mano y mostrar la señal correcta. |
| 8 | Zona Rápida | Pasa | Pasa | Localizar hielo cercano y señalar su dirección. |
| 9 | Zeus Dice | Pasa | Pasa | Recibir la orden real del chat, mostrarla y retirarla al expirar. |
| 10 | Pozo de Agua | Pasa | Pasa | Distinguir agua libre de superficies cubiertas en el mapa real. |
| 11 | Cortacésped | Pasa | Pasa | Identificar hierba cercana y actualizar la dirección al desplazarse. |
| 12 | Cazador de Granja | Pasa | Pasa | Leer la etiqueta del animal señalado y manejar la ausencia de puntos. |

Quedan sin verificar el inicio desde un único EXE, la aparición de las casillas en pantalla, los clics reales, la lectura del marcador del servidor, el cambio de ronda, la recuperación del perfil tras cerrar y abrir el cliente y las funciones anteriores en partida. No se modificaron los perfiles personales.

# Blxsy · PartyGames

[Solicitud de actualización](PROMPT-PARTYGAMES.md) · [Guía de las 28 rondas](Guia-Party-Games.html) · [Registro histórico de verificación](dist/exe-verification.txt)

Este repositorio contiene una **copia parcial para revisar la interfaz**. El requisito de obtener un único EXE con `build.bat` sigue pendiente. La copia publicada carece de los componentes de inyección, del cliente completo, de los binarios y de los scripts que los empaquetan. El informe de `dist` corresponde a una versión anterior.

## Revisión del 17 de diciembre

Para compartir esta revisión, empieza por el [contexto para Gemini](CONTEXTO-GEMINI-PARTYGAMES.txt) y la [auditoría del menú con las 51 claves](AUDITORIA-PARTYGAMES-JAVA.md). El informe distingue las diez filas principales de los otros dieciocho ajustes visuales e incluye el fragmento del constructor que define su orden. La prueba de los interruptores se hizo en memoria. La comprobación en pantalla sigue pendiente.

## Archivos publicados

- [RoundVisuals.java](java/com/destroy/module/impl/partygames/RoundVisuals.java) y [ExtraVisuals.java](java/com/destroy/module/impl/partygames/ExtraVisuals.java) contienen el catálogo visual de 10 y 18 rondas, respectivamente.
- [Interfaz](java/com/destroy/gui), [ajustes](java/com/destroy/module/setting) y [configuración](java/com/destroy/config) contienen fuentes de referencia. Algunas dependen de clases del cliente ausentes de esta copia.
- [Pruebas originales](tests) conserva las comprobaciones de detección, presentación y orden interno. Estas clases necesitan dependencias del proyecto completo. La prueba del menú examina ajustes en memoria.
- [Rules.java](PartyHUD/src/Rules.java) y [Check.java](PartyHUD/Check.java) son las reglas y pruebas aisladas del prototipo anterior. Se pueden probar con un JDK sin instalar Minecraft ni Forge.

## Comprobación independiente

Con JDK 11 en PowerShell, desde la raíz del repositorio, ejecuta los siguientes comandos.

```powershell
$destino = Join-Path ([System.IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $destino | Out-Null
javac -proc:none --release 8 -encoding UTF-8 -d $destino PartyHUD/src/Rules.java PartyHUD/Check.java
if ($LASTEXITCODE -ne 0) { throw 'Falló la compilación de las reglas' }
java -Xverify:all -cp $destino partyhud.Check
if ($LASTEXITCODE -ne 0) { throw 'Falló la prueba de reglas' }
```

La verificación local pasó para los diez nombres, las transiciones, los marcadores ambiguos y los casos de agua libre, cubierta o ausente. También se cotejaron los 28 nombres únicos y la posición de las diez opciones en el código original. Queda pendiente la validación visual en una aplicación ejecutable.

COBBLEVERSE PROGRESSION - PROYECTO FUENTE v0.1.2
Minecraft 1.21.1 / Fabric / Cobblemon 1.8.4

QUE HACE ESTA PRIMERA VERSION
- Kanto (Gen 1) empieza desbloqueado.
- Bloquea los spawns naturales del sistema PlayerSpawner de Cobblemon para generaciones superiores.
- Lee la generación desde las etiquetas oficiales de cada especie (gen1, gen2...; también gen7b/gen8a).
- Guarda el progreso en cobbleprogress.json dentro de la carpeta del mundo.
- No reemplaza ni modifica los pools/datapacks de Cobbleverse.
- No filtra equipos de entrenadores, gimnasios, Alto Mando ni Pokémon creados por comandos.
- Las especies/mods que no tengan etiqueta genérica reconocible se dejan pasar para no bloquear contenido personalizado.

COMANDOS (OPERATOR NIVEL 2)
/cobbleprogress status
/cobbleprogress unlock johto
/cobbleprogress unlock hoenn
/cobbleprogress unlock sinnoh
/cobbleprogress unlock teselia
/cobbleprogress unlock kalos
/cobbleprogress unlock alola
/cobbleprogress unlock galar
/cobbleprogress unlock hisui
/cobbleprogress unlock paldea
/cobbleprogress reset

Desbloquear una región también desbloquea todas las generaciones anteriores.
Galar e Hisui comparten Gen 8.

COMPILAR EN WINDOWS
1. Descomprime este proyecto en una carpeta.
2. Crea la carpeta libs si no existe.
3. Copia el JAR que adjuntó el usuario (Cobblemon-fabric-1.8.4+1.21.1.jar) a libs y renómbralo exactamente Cobblemon.jar.
4. Asegúrate de tener Java 21.
5. Ejecuta build.bat. Descargará Gradle y las dependencias necesarias si tienes conexión.
6. Si termina correctamente, el mod estará en build\libs\cobbleverse-progression-0.1.0.jar.

INSTALACION
Instala el JAR compilado en mods tanto para la prueba local (Modrinth) como en el servidor Fabric. Debe estar presente Cobblemon 1.8.4 y Fabric API 0.116.6+1.21.1 o compatible.
Haz copia de seguridad antes de probar en el mundo principal.

ALCANCE / PENDIENTE DE VALIDACION
Esta primera iteración filtra el spawn natural de mundo asociado a PlayerSpawner. No pretende bloquear apariciones por pesca, Poké Snacks, hábitats activados, huevos, evolución, intercambios ni métodos de obtención especiales. Tampoco implementa todavía la exclusividad de legendarios, singulares y Ultraentes por eventos; eso será una fase independiente.

El proyecto fuente se ha preparado a partir de las APIs observadas en Cobblemon 1.8.4. En este entorno no hay Gradle instalado y no ha sido posible descargar la distribución, por lo que este ZIP todavía no equivale a un JAR compilado ni a una prueba en ejecución. Compila en tu PC con build.bat y comparte cualquier error antes de instalarlo en el servidor.


Corrección v0.1.2: se añade Kotlin stdlib 2.2.20 como dependencia compileOnly para resolver kotlin.jvm.functions.Function1 y kotlin.DeprecationLevel al compilar contra la API Kotlin de Cobblemon. En ejecución, Cobblemon aporta Fabric Language Kotlin.


VERSION 0.1.3 - LIMITE DE NIVEL PARA SPAWNS NATURALES

Comandos nuevos:
- /cobbleprogress levelcap 15   -> establece nivel máximo 15 para spawns naturales.
- /cobbleprogress levelcap 25   -> ejemplo de otro límite.
- /cobbleprogress levelcap off  -> desactiva el límite.
- /cobbleprogress status        -> muestra región desbloqueada y límite de nivel.

El límite se aplica exclusivamente a entidades generadas por PlayerSpawner, la ruta
de spawn natural de Cobblemon. No modifica equipos de entrenadores, Pokémon creados
por comandos ni otros spawners. El límite se guarda en cobbleprogress.json.
El comando /cobbleprogress reset reinicia las regiones a Kanto pero conserva el límite.


VERSION 0.1.4 - NIVEL MINIMO DE EVOLUCION

El mod consulta los datos de evolución cargados por Cobblemon 1.8.4. Para cada
spawn natural comprueba la preevolución y las rutas de evolución que conducen a
la especie/forma generada. Si la ruta requiere un nivel mínimo y el Pokémon
aparece por debajo de ese nivel, el spawn se cancela (no se sube su nivel).

Si el límite máximo configurado queda por debajo del mínimo evolutivo de una
especie, esa especie/forma no puede aparecer de forma natural hasta que se suba
el límite o se desactive. Las evoluciones por piedra, intercambio u otros
métodos sin LevelRequirement no reciben un mínimo inventado.

Solo se aplica a PlayerSpawner. Los equipos de entrenadores, comandos y otros
spawners quedan fuera de esta comprobación.


VERSION 0.1.5 - CONTROL DE LEGENDARIOS, MÍTICOS Y ULTRAENTES

Por defecto quedan bloqueados los Pokémon con etiquetas oficiales de Cobblemon:
- legendary (incluye restricted, legendarios restringidos)
- mythical (singulares / míticos)
- ultra_beast (Ultraentes)

Este filtro se aplica únicamente a los spawns naturales de PlayerSpawner.
No modifica equipos de entrenadores, gimnasios, Alto Mando ni Pokémon creados
mediante comandos. No sustituye ni modifica los datapacks/pools de Cobbleverse.

COMANDOS NUEVOS (OPERATOR NIVEL 2)
/cobbleprogress special status
/cobbleprogress special all on
/cobbleprogress special all off
/cobbleprogress special category legendary on|off|default
/cobbleprogress special category mythical on|off|default
/cobbleprogress special category ultra_beast on|off|default
/cobbleprogress special pokemon <especie> on|off|default

Prioridad de configuración:
1. Ajuste individual de especie.
2. Ajuste de categoría.
3. Ajuste global.

"all on" y "all off" establecen el estado global y borran las excepciones previas.
"default" elimina la excepción de la especie/categoría y hace que herede el nivel
superior. Los cambios se guardan en cobbleprogress.json.

IMPORTANTE:
Esta versión se entrega como proyecto fuente. Debe compilarse con Java 21 y el
Cobblemon-fabric-1.8.4+1.21.1.jar dentro de libs/Cobblemon.jar. No se ha podido
compilar ni probar en ejecución en este entorno porque el JAR de Cobblemon no
está incluido en el archivo fuente adjunto. La clasificación usa las etiquetas
oficiales legendary, restricted, mythical y ultra_beast de Cobblemon 1.8.4.

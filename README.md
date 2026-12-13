# Jahir's Legend

Jahir's Legend es un videojuego 2D de **scroll vertical** con vista desde arriba, hecho en **Java + JavaFX** para la clase de Programación Orientada a Objetos.

En el juego, Jahir, el guardián de Altobosque, avanza por el bosque. Debe esquivar obstáculos, derrotar a las criaturas que se volvieron agresivas y recolectar ítems. Al final se enfrenta al **Rey Jabalí Sombrío**.

---

## ⚡ Forma fácil (recomendada)

1. Descomprime el ZIP (clic derecho → **Extraer todo**).
2. Abre la carpeta y haz doble clic en **`JUGAR.bat`**.

Ese archivo hace todo solo: si faltan las imágenes, las copia del pack en Descargas; si no tienes Java o Maven, descarga copias portátiles; después compila y abre el juego. La primera vez tarda unos minutos; después abre en segundos.

### Descargar y jugar sin instalar nada

En la sección **Releases** de este repositorio está **`JahirsLegend-Windows.zip`**. Se descomprime en cualquier PC con Windows y se abre **`JahirsLegend.exe`**: ya trae su propio Java y todas las imágenes adentro.

### Preparar la entrega

**`PREPARAR-ENTREGA.bat`** hace todo de una vez:

1. Copia las imágenes del pack dentro del proyecto.
2. Compila el juego.
3. Verifica que el `.jar` traiga todas las imágenes.
4. Crea la carpeta `entrega/` con `JahirsLegend-Windows.zip` (el `.exe` con Java incluido) y `JahirsLegend.jar`.

---

## 1. Requisitos (solo si no usas JUGAR.bat)

- **JDK 17 o superior.**
- **Maven.** Ya viene incluido en NetBeans e IntelliJ.

## 2. Instalación (una sola vez)

1. Las imágenes del pack deben estar en `src/main/resources/assets/`. Este repositorio ya las incluye; si faltan, `JUGAR.bat` las copia solo. Para comprobarlo, debe existir `src/main/resources/assets/Character/Idle/Idle-Sheet.png`.
2. Abre la carpeta del proyecto en NetBeans o IntelliJ. Ambos la reconocen como proyecto Maven.

## 3. Ejecutar

| Dónde | Cómo |
|---|---|
| NetBeans | Botón **Run**. `nbactions.xml` ya lo configura para usar `javafx:run`. |
| IntelliJ | Panel Maven → Plugins → javafx → `javafx:run`. También funciona ejecutar `jahirslegend.Launcher`. |
| Consola | `mvn javafx:run` |
| Producto empaquetado | `mvn package`, luego doble clic en `target/JahirsLegend.jar` o `java -jar target/JahirsLegend.jar` |

Si falta alguna imagen, el juego no se cierra. Muestra una pantalla con la lista exacta de los archivos que faltan.

## 4. Controles

| Acción | Teclas |
|---|---|
| Moverse (8 direcciones) | W A S D |
| Disparar en 8 direcciones | FLECHAS (se combinan para diagonales) |
| Disparar hacia el cursor | Clic izquierdo del mouse |
| Disparar hacia donde mira Jahir | ESPACIO / J / Z |
| Salto rápido (invulnerable un instante) | SHIFT / K / X |
| **SUPER** "Furia del Bosque" (cuando la barra está llena) | Q / L / C |
| Pausa | P / ESC |
| Ver cajas de colisión | F3 |

---

## 5. Cómo cumple cada requisito

| Requisito del documento | Dónde está |
|---|---|
| Vista superior y scroll vertical de abajo hacia arriba | `Camara`, `TileMap` |
| El escenario avanza cuando el jugador avanza y no se puede retroceder | `Camara.seguir()` solo mueve la cámara hacia arriba. `Jugador` no puede bajar de la parte inferior de la pantalla. |
| Movimiento en 8 direcciones y disparo hacia el frente | `Jugador.actualizar()` y `Jugador.apuntarYDisparar()`. Además del frente, se puede disparar en 8 direcciones o hacia el mouse. |
| Escenario de ancho fijo | `Config.COLUMNAS` (16 tiles) |
| **Tile Map** (matriz de índices de imágenes) | `TileMap`. La matriz es `int[][] mapa`. Los tiles (pasto, sendero con bordes según sus vecinos y adoquines) se generan en pixel art con `SueloProcedural`, con una paleta distinta por nivel. |
| Obstáculos variados que obligan a buscar rutas | `Arbol`, `Roca`, `Edificio`, `Colmena`. Nunca se colocan sobre el sendero, así siempre hay una ruta. |
| Obstáculos generados cada cierta distancia, en posición aleatoria, y eliminados al salir de la pantalla | `GeneradorObstaculos` y `Mundo.debeEliminarse()` |
| Al chocar con un obstáculo se pierde | `Jugador`: chocar con un obstáculo cuesta una vida |
| **3 tipos de enemigos**, aparición **planificada**, siempre se mueven hacia el jugador y son destructibles | `Jabali`, `Abeja`, `Caracol`. La planificación está en `niveles/nivelN.txt` (líneas `evento=`). |
| Ítems (vidas, puntos) | `ItemCorazon`, `ItemGema`, `ItemPoder` |
| Personajes guardados en un **ArrayList** y recorridos en el ciclo principal | `Mundo.objetos` |
| Imágenes cargadas al inicio en un **HashMap** | `GestorImagenes.IMAGENES` (se cargan una vez con `Recursos.cargarTodo()`) |
| Colisiones con un atributo tipo Rectangle | `ObjetoJuego.limites` (`Rectangle2D`) |
| **Top 10** en archivo de texto, con el nombre pedido mediante un cuadro de diálogo | `Puntuaciones` (archivo `puntuaciones.txt`) y `Juego.pedirNombre()` (`TextInputDialog`) |
| Puntuación actual como un número simple | `HUD` |
| Ciclo de juego | `Juego.iniciar()` y `Juego.cuadro()` (`AnimationTimer`) |
| Manejo de archivos | Niveles (`BufferedReader`), puntuaciones (lectura y escritura) y `sprites.properties` |

### Conceptos de POO

- **Herencia:**
  - `ObjetoJuego` → `Personaje` → `Jugador`
  - `ObjetoJuego` → `Personaje` → `Enemigo` → `Jabali` → `JefeJabali`
  - `ObjetoJuego` → `Personaje` → `Enemigo` → `Abeja`
  - `ObjetoJuego` → `Personaje` → `Enemigo` → `Caracol`
  - `ObjetoJuego` → `Obstaculo` → `Arbol` / `Roca` / `Edificio` / `Colmena`
  - `ObjetoJuego` → `Item` → `ItemCorazon` / `ItemGema` / `ItemPoder`
  - `ObjetoJuego` → `Proyectil`, `OndaSuper`, `Decoracion`, `Portal`
- **Clases y métodos abstractos:**
  - `ObjetoJuego.actualizar()` y `ObjetoJuego.dibujar()`
  - `Enemigo.comportamiento()`
  - `Item.aplicar()`
- **Sobrescritura (@Override):**
  - Cada enemigo tiene su propio `comportamiento()`.
  - `Caracol.recibirDanio()` y `JefeJabali.recibirDanio()` ignoran el daño cuando el caracol está escondido o el jefe se está presentando.
  - `JefeJabali.dibujar()` agrega un aura.
  - `Caracol.alSerGolpeadoPorSuper()` rompe su concha y `JefeJabali.empujar()` no hace nada porque el jefe es demasiado pesado.
- **Sobrecarga:**
  - `recibirDanio()` / `recibirDanio(int)`
  - `setPosicion(double, double)` / `setPosicion(Point2D)`
  - `Proyectil(x, y, delJugador)` / `Proyectil(x, y, vx, vy, delJugador)`
  - `Animacion(hoja, fps, ciclica)` / `Animacion(hoja, fps, ciclica, invertida)`

## 6. SUPER, combos y tutorial

- **Barra SUPER:** cada golpe que acierta Jahir la llena, y derrotar enemigos la llena más rápido. Cuando está llena, **Q** suelta una onda expansiva que golpea a todos los enemigos que alcanza, rompe la concha de los caracoles, borra los disparos del jefe y pone la cámara lenta un instante.
- **Combos:** los golpes seguidos (sin recibir daño) suben el contador. Cada enemigo derrotado da hasta el doble de puntos según el combo.
- **Sensación de impacto:** pausa breve al derrotar enemigos, empuje al golpearlos, números flotantes de puntaje, sacudida de cámara, destello rojo al recibir daño y estela durante el salto.
- **Tutorial (nivel 1):** muestra las teclas dibujadas en pantalla, que se hunden al presionarlas, y avanza cuando el jugador realiza cada acción. Al llegar al paso del SUPER regala la barra llena para probarlo.
- **Seleccionar nivel:** opción del menú para empezar directo en cualquiera de los 4 niveles.

## 7. Niveles

| Nivel | Nombre | Qué tiene |
|---|---|---|
| 1 | El Prado de Altobosque | Casas, árboles verdes y amarillos. Aparecen caracoles y jabalíes. |
| 2 | El Bosque Dorado | Árboles dorados. Llegan las abejas. |
| 3 | La Arboleda Carmesí | Árboles rojos y oscuros al atardecer. Aparecen los tres tipos de enemigos. |
| 4 | El Corazón Sombrío | Es de noche y solo se ve alrededor de Jahir. Termina en la arena del **jefe**, que tiene 3 fases: embiste, invoca abejas desde las colmenas y lanza ondas sombrías. |

Cada nivel es un archivo de texto en `src/main/resources/niveles/`. Ahí se puede cambiar la longitud, los árboles, la densidad de obstáculos y la lista de enemigos planificados, sin tocar el código.

## 8. Uso de los assets

| Carpeta | Uso |
|---|---|
| `Character/` | **Jahir, el héroe.** Idle, Run, Attack-01 (al disparar), Jump-Start y Jump-End (salto rápido), Dead, y Jump-All (celebración). |
| `Mob/Boar/` | **Jabalí:** Idle, Walk, Run (embestida), Hit-Vanish (muerte). Las versiones *White* se usan para el destello al recibir un golpe. |
| `Mob/Boar/` (*Black*) | **Rey Jabalí Sombrío**, el jefe, en tamaño gigante. |
| `Mob/Small Bee/` | **Abeja:** Fly, Attack, Hit. |
| `Mob/Snail/` | **Caracol:** walk, Hide (se esconde en la concha), Dead. |
| `Trees/` | Los 5 colores de árbol y el fondo de las pantallas. |
| `Assets/` | Rocas y arbustos. `Hive.png` y `Buildings.png` traen piezas sueltas, no objetos completos: la colmena se dibuja en pixel art por código y las casas están desactivadas (`usar.edificios` en `sprites.properties`). |
| `Background/` | Fondo del menú. |
| `HUD/` | `Base-01.png` es un kit de interfaz completo; se carga, pero el HUD se dibuja con código. |

### Ajustes de sprites

El juego detecta automáticamente cuántos frames tiene cada hoja. En la consola imprime lo que detectó, por ejemplo:

```
[Sprites] Character/Run/Run-Sheet.png   8 frames de 80x64
```

Para corregir algo, edita `src/main/resources/config/sprites.properties`:

- Para forzar la cantidad de frames de una hoja: `frames.Character/Run/Run-Sheet.png=8`
- Si un personaje camina "de espaldas", cambia `mira_izquierda.<grupo>` a `true`.

---

**Créditos gráficos:** pack *Legacy Fantasy – High Forest*, descargado de itch.io. En el informe hay que citar a su autor según la licencia del pack. Todo el código es propio del proyecto.

# Ratti — especificación de diseño (Figma UX v1)

Hay dos archivos. El que implementás es [Ratti — UX v1](https://www.figma.com/design/ioUTuMmVUtinp0KFdqDQh9/Ratti-%E2%80%94-UX-v1) (`fileKey` `ioUTuMmVUtinp0KFdqDQh9`): la fuente de verdad, ya validada por Gabriel. Puede ir un paso adelante de la app; esos frames llevan la anotación `Pendiente en la app · #N` hasta que el PR se mergea. El otro es [Ratti — Laboratorio](https://www.figma.com/design/6cvz2YK2IvMIhFhmyVIIFM) (`fileKey` `6cvz2YK2IvMIhFhmyVIIFM`): ahí se exploran las opciones, una página por issue (`#N · título`), con Opciones, Elegido y Descartado. No lo leas para programar. El diseño elegido se copia a UX v1 antes de escribir código. Si al programar falta un estado, un texto o un caso borde, no lo inventes: parás y lo reportás. O entra primero a UX v1, o el código sigue a Figma al 100 %.

Páginas, leídas el 4/12/2026. Foundations `707:455`, Componentes `707:456`, Inicio `707:457`, Tarjeta `707:458`, Historial `707:459`, Ahorros `707:460`, Sobra del sueldo `309:657`, Login `179:657`. El Inicio canónico es `170:512`. No se modificó el archivo. Ante una diferencia entre esta spec y el archivo, manda Figma.

**Cómo leer esta spec.** Los tokens que hay que implementar son los de la lámina **Foundations** (`37:801`) y los valores *realmente aplicados* en las pantallas. En el archivo también hay colecciones de variables (violeta/menta/gris) y estilos de texto en Inter: **no están ligados a ningún nodo de las pantallas** y no deben usarse.

Todos los textos, montos, fechas, porcentajes y nombres de comercios o bancos que aparecen abajo son **datos de ejemplo**, salvo que se indique lo contrario (estructura, tokens y medidas sí son de diseño).

Capturas 1× (390×844, y la tab bar a tamaño natural) en `docs/figma/`.

---

## 1. Color

No hay estilos de pintura (`Paint styles`) en el archivo. Los colores MONI están hardcodeados en las pantallas y documentados en Foundations.

| Token (Foundations) | Hex | Uso principal |
|---|---|---|
| Cream | `#F8F4EB` | Fondo de pantalla, status bar, nav, contenido |
| Ink | `#101013` | Texto e iconos, regla de 2 px, pastillas oscuras, trazo de la tab bar |
| Cobalt | `#2C3CFA` | Bloque de saldo (Inicio), héroe de mes, barra de noviembre, “VER TODOS”, badge Netflix, barras de categoría |
| Pink | `#FF6FBA` | Tarjeta Visa, punto de marca, sol, orbes, filas de cuota, barras de historial (meses en rango) |
| Lime | `#DFFF42` | Cinta, pastillas sobre cobalto, acentos (subrayado, destellos, tab activa, mes actual, tarjeta USDC sin asignar, fill del colchón) |
| Tangerine | `#FF9C50` | Tarjeta Amex, centro del sol, badge YPF |
| Teal | `#72E6EC` | Orbe turquesa, badge Jumbo/Farmacity, swatch del colchón |
| White | `#FFFFFF` | Superficie de filas y cards, texto sobre cobalto, tab bar |
| Danger | `#E0243A` | Barra de septiembre (mes que se pasó del tope) |

Colores de apoyo que aparecen en pantalla y no tienen swatch en Foundations:

| Nombre sugerido | Hex | Uso |
|---|---|---|
| Danger dark | `#B5152C` | Monto y % en rojo (septiembre, resultado de Casa) |
| Danger subtle | `#FDE8EA` | Fondo de la fila de septiembre |
| Ink 72% | `#101013B8` | Captions secundarios (USD a mercado, “de $2.000.000”, lotes) |
| Ink 12% | `#1010131F` | Track de semáforos y barras de progreso sobre fondo claro |
| Ink 14% | `#10101324` | Sombra de la tab bar |
| Ink 30% | `#101013` a 30% | Píldora del home indicator (en la mayoría de las pantallas) |
| White 85% | `#FFFFFFD9` | Texto “por día” sobre la tarjeta de saldo |
| White 28% | `#FFFFFF47` | Track del semáforo sobre cobalto |
| White 30% | `#FFFFFF` a 30% | Orbe decorativo sobre Visa / CardTile |
| Ocio | `#C7C2FF` | Fondo del ícono de categoría Ocio |
| Mascotas | `#FFCBA3` | Fondo del ícono de categoría Mascotas |
| Salud | `#FFC2E0` | Fondo del ícono de categoría Salud |
| Extraordinario | `#A8F0C0` | Fondo del ícono de categoría Extraordinario |
| Otros | `#E3DDC8` | Fondo del ícono de categoría Otros |

En las tiles de tarjeta, el nombre del banco va en Ink con **opacidad 0,7**.

### Variables de Figma (no usar para implementar)

Hay tres colecciones, **ninguna variable está bound** a las 9 pantallas (`boundCount = 0`):

- **Primitives** (modo Value): escalas `violet/*`, `mint/*`, `gray/0–900`, `amber/*`, `red/*`. No coinciden con los hex MONI.
- **Color** (modo Light): semánticos tipo `color/bg/canvas` → `#F7F7FA`, `color/bg/brand` → violeta `#6D3FD9`, etc.
- **Spacing** (modo Value): ver la sección 3. Los valores numéricos sí coinciden con la escala usada, pero **tampoco están ligados** a los nodos.

---

## 2. Tipografía

La lámina Foundations indica, y las pantallas cumplen:

- **Archivo Black Regular** — titulares y montos
- **DM Sans Bold** — filas, pastillas y etiquetas fuertes
- **DM Sans Medium** — meta, captions y hora
- **DM Sans ExtraBold** — cintas y overlines
- **Noto Sans JP Bold 8/10** — microtexto decorativo “今月の残高” del Inicio anterior (ejemplo; se quitó en Inicio v2)

El letter-spacing es **0** salvo donde se indica. Inicio v2 aplica tracking explícito en la píldora del ciclo (0,44), etiquetas del saldo (0,72), estado (0,44), “VER TODOS” (0,48) y botón de cuenta (0,48). No hay estilos de efecto. Hay 10 **text styles** locales llamados `Ratti/Display`, `Ratti/Title`, etc., todos en **Inter**, y **ningún texto de las pantallas los usa**.

Recetas realmente usadas (familia / peso / tamaño / interlineado):

### Archivo Black Regular

| Tamaño / interlínea | Uso |
|---|---|
| 42 / 48 | Saldo principal de Inicio v2 |
| 28 / 32 | Títulos HISTORIAL y AHORROS; total a pagar; montos de bolsillos |
| 28 / 30 | Saludo de Inicio v2; monto gastado en el héroe de noviembre |
| 26 / 30 | Monto de CardTile |
| 26 / 28 | Saludo de Inicio anterior |
| 22 / 28 | Nombre del banco en detalle Colchón |
| 22 / 26 | Fecha de vencimiento en el héroe Visa |
| 22 / 24 | Títulos de sección en otras pantallas |
| 18 / 22 | Títulos de sección en Inicio v2 (“TUS TARJETAS”, “ÚLTIMOS CONSUMOS”, “TU CUENTA”) |
| 20 / 24 | Título de NavHeader |
| 18 / 22 | “GASTO VS TOPE” |
| 16 / 18 | Marca de la tile (Visa/Amex) |

### DM Sans Bold

| Tamaño / interlínea | Uso |
|---|---|
| 17 / 24 | Importe de TxRow |
| 17 / 22 | Título e importe de CuotaRow y de movimientos de ahorros |
| 17 / 17,7 | Comercio en TxRow |
| 16 / 20 | Mes e importe en MonthRow |
| 14 / 18 | Categoría e importe en CategoryRow |
| 13 / 16 | Segmented control; porcentaje en MonthRow |
| 11 / 14 | “VENCE EL…”, “QUEDA 21,5%”, labels de barras |
| 11 / 13 | Texto de pastillas (“TE QUEDAN”, “VISA · SANTANDER”) |
| 10 / 12 | Pastilla editorial “NOVIEMBRE · CIERRA 26/11” |

### DM Sans Medium

| Tamaño / interlínea | Uso |
|---|---|
| 13 / 18 | Captions de bolsillos y USD |
| 13 / 16 | Hora de la status bar (“9:41”) |
| 12 / 16 | Porcentaje de categoría; subtítulo del héroe de noviembre |
| 11 / 16 | Lotes y nota de tipo de cambio |
| 11 / 14 | Banco en la tile (además, opacidad 0,7); metas del semáforo; “TOPE …” |
| 11 / 13 | “TOTAL A PAGAR”, “VENCIMIENTO” |
| 11 / 11,4 | Categoría/fecha en TxRow |

### DM Sans ExtraBold

| Tamaño / interlínea | Uso |
|---|---|
| 11 / 14 | Cinta de Inicio; overlines (“TOTAL A MERCADO”, “COLCHÓN”, “DÓNDE ESTÁ”, “MOVIMIENTOS”) |
| 11 / 12 | “VER TODOS” (color Cobalt) |

---

## 3. Espaciado, radios, sombras, trazos e iconos

Regla general, confirmada en las pantallas:

- margen lateral **24**
- entre secciones **16**
- dentro de una sección (título → contenido, gaps internos) **8**
- padding de card grande **16**
- padding de fila chica **12**
- la columna de contenido deja **88** de padding inferior para que la tab bar flotante no tape el final de la lista

Escala de la colección Spacing (valores, no bindings): `space/1=4`, `2=8`, `3=12`, `4=16`, `5=20`, `6=24`, `8=32`, `10=40`, `12=48`. También `radius/sm=8`, `md=12`, `lg=16`, `xl=20`, `full=999`; `size/icon-sm=20`, `icon=24`, `avatar=40`, `touch=44`, `bar=8`.

Radios realmente usados:

| Radio | Uso |
|---|---|
| 24 | Cards grandes de Ahorros (héroe y bolsillos) |
| 22 | Tarjeta de saldo, héroe Visa, héroe de noviembre, ChartCard; círculo de tab activa (44×44) |
| 20 | Tarjeta de saldo v2 |
| 20 | Avatar de Inicio (círculo 40×40) |
| 18 | CardTile, SegmentedControl, CatsCard |
| 15 | TxRow, CuotaRow, MonthRow, fila de movimiento, GoalRow |
| 14 | Segmento activo (36 de alto); pastilla “TE QUEDAN” |
| 13 | Pastillas editoriales / “VISA · SANTANDER” / “NOVIEMBRE · CIERRA 26/11” |
| 8 | Barras del gráfico |
| 4 | Tracks de 8 px (saldo, cuotas, colchón) |
| 3 | Tracks de 6 px (categorías) |
| 100 / 999 | Tab bar (píldora), badge de movimiento, home indicator |

Sombra (única, sin effect style):

- Tab bar: `DROP_SHADOW`, blur **18**, offset **(0, 6)**, spread **0**, color `#10101324`

Trazos:

- Tab bar: Ink `#101013`, **1,5** px
- Iconos de la tab bar: Ink, **1,83333** (el SVG exportado; en la lámina se lee como 1,8)
- Chevron atrás (NavHeader): Ink, **2** px
- No hay borde en las cards ni en las filas

Tamaños de icono / avatares:

| Medida | Uso |
|---|---|
| 44×44 | Hit area de atrás y de cada tab; trailing vacío del NavHeader |
| 40×40 | Avatar de Inicio |
| 28×28 | Destello lima junto a HISTORIAL / AHORROS |
| 24×24 | Icono atrás (dentro de 44×44) |
| 22×22 | Iconos de la tab bar (casa, billetera, barras) |
| 12×12 | Swatch de color en PocketCard |
| 10×10 | Punto rosa al lado de “RATTI” |
| 46×46 | Badge circular de TxRow |
| 48×48 | Motivo sol en Inicio |

---

## 4. Tamaño de frame

Todas las pantallas principales miden **390×844**.

Estructura de chrome común, de arriba hacia abajo:

1. **StatusBar** 390×44, padding `14, 24, 0, 24`, fondo Cream. Hora a la izquierda (DM Sans Medium 13/16, Ink). Iconos de señal y batería a la derecha (49×12, gap 6). Es chrome de dispositivo: no hace falta reproducirlo 1:1 en Android (se usa la status bar del sistema).
2. Contenido (header propio de cada pantalla + lista), con padding inferior **88**.
3. **TabBar** flotante 239×67 en `(75,5, 723)` — centrada: `(390 − 239) / 2 = 75,5`. Se superpone al contenido.
4. **HomeIndicator** 390×34 en y=810, píldora 134×5, radio 100, Ink al 30% en Inicio, detalles e Historial. En las cuatro pantallas de Ahorros el volcado no reportó opacidad (posible inconsistencia del archivo). Es chrome de iPhone: en Android corresponde el gesture/navigation inset, no dibujar la píldora.

---

## 5. Componentes compartidos

### Tab bar — `Moni / TabBar` (`36:298`)

Cuatro variantes: `Active=Inicio` (`36:299`), `Active=Tarjetas` (`745:1616`), `Active=Ahorros` (`55:346`), `Active=Historial` (`36:307`). Todas 239×67.

- Layout horizontal, gap **12**, padding **10** vertical / **12** horizontal, align center
- Fondo White, trazo Ink 1,5, radio **100**
- Sombra: blur 18, offset (0, 6), `#10101324`
- Cuatro tabs de **44×44**, radio 22. La activa tiene fill Lime; las inactivas, sin fill
- Icono 22×22 centrado, trazo Ink 1,83333, puntas y uniones redondas. Glifos: **casa** (Inicio), **tarjeta** (Tarjetas), **alcancía** (Ahorros), **barras** (Historial), en ese orden. No son los iconos Material Home / CreditCard / Savings / History
- Sin labels de texto

### NavHeader — `Moni / NavHeader` (`36:315`)

390×52, horizontal, padding **4** vertical / **16** horizontal, fondo Cream.

- Atrás: 44×44, icono 24×24, chevron Ink stroke 2
- Título: Archivo Black 20/24, Ink (ejemplo: “Visa”, “Colchón”, “Noviembre”)
- Trailing: 44×44 vacío

### CardTile — `Moni / CardTile` (`26:264`)

252×94. Variantes `Color=Pink` (`#FF6FBA`) y `Color=Orange` (`#FF9C50`). Vertical, gap 4, padding 12, radio 18, clip. Orbe blanco al 30%, 72×72, asomando arriba a la derecha.

- Marca: Archivo Black 16/18, Ink
- Banco: DM Sans Medium 11/14, Ink al 70%
- Monto: Archivo Black 26/30, Ink
- Vencimiento: DM Sans Bold 11/14, Ink

### TxRow — `Moni / TxRow` (`26:279`)

342×71. Horizontal, gap 12, padding 0 vertical / 12 horizontal, radio 15, fondo White.

El círculo es `Ratti / Icono de categoría` (`1003:125`), de 46×46 y radio 999, con el glifo de 22×22 centrado. El color lo fija la categoría de la planilla. El trazo exportado mide 1,83333, con puntas y uniones redondas, igual que la tab bar. La lámina `1003:6114` dice «trazo 2». El SVG del componente usa un viewport de 22 y el trazo queda en 1,83333. El código usa ese SVG.

`Moni / TxRow Etiqueta` (`473:781`) usa el mismo círculo. La pastilla lima (FIJO, SUSCRIPCIÓN, CUOTA, CONSUMO) y el texto de al lado quedan como estaban. La pestaña Cuotas (`Moni / CuotaRow`) no tiene círculo. `CategoryRow` del historial tampoco.

- Comercio: DM Sans Bold 17/17,7
- Categoría/fecha: DM Sans Medium 11/11,4
- Importe: DM Sans Bold 17/24, alineado a la derecha

#### Variantes de `Ratti / Icono de categoría` (`1003:125`)

Leídas el 11/12/2026 junto con la lámina `1003:6114`. `get_variable_defs` en `1003:125` devolvió `{}`: los hex están en el nodo. Donde el hex ya existe en Foundations, el código usa ese token.

La categoría sale del texto de la planilla. Se compara sin mayúsculas, sin tildes y con los espacios colapsados. `Casa/hogar` y `Casa y hogar` son la misma variante. Si el texto viene vacío o no está en la tabla, va Genérico. `Otros` es una categoría propia, distinta del respaldo.

| Variante | Planilla | Fondo | Ícono | Nodo |
|---|---|---|---|---|
| Súper | SUPER | Lime `#DFFF42` | carrito, `#101013` | `1003:126` |
| Transporte | TRANSPORTE | Tangerine `#FF9C50` | auto, `#101013` | `1003:131` |
| Comida fuera | COMIDA FUERA | Pink `#FF6FBA` | cubiertos, `#101013` | `1003:137` |
| Suscripciones | SUSCRIPCIONES | Cobalt `#2C3CFA` | flechas, `#FFFFFF` | `1003:142` |
| Ocio | OCIO | `#C7C2FF` | ticket, `#101013` | `1003:148` |
| Casa y hogar | CASA/HOGAR | Teal `#72E6EC` | casa, `#101013` | `1003:154` |
| Mascotas | MASCOTAS | `#FFCBA3` | huella, `#101013` | `1003:158` |
| Salud | SALUD | `#FFC2E0` | corazón con pulso, `#101013` | `1003:164` |
| Fijos | FIJOS | Ink `#101013` | recibo, `#DFFF42` | `1003:168` |
| Extraordinario | EXTRAORDINARIO | `#A8F0C0` | rayo, `#101013` | `1003:173` |
| Otros | OTROS | `#E3DDC8` | etiqueta, `#101013` | `1003:176` |
| Genérico | cualquier otra, o vacía | White, borde 1,5 `#101013` al 14% | etiqueta, `#101013` al 60% | `1003:180` |

### SegmentedControl — `Moni / SegmentedControl` (`473:759`, variante de 3)

342×44, radio 18, fondo White, gap 4, padding 4. Variantes `Active=Consumos` y `Active=Cuotas`. Cada segmento 165×36, radio 14. El activo lleva fill Lime. Texto: DM Sans Bold 13/16, Ink.

### CuotaRow — `Moni / CuotaRow` (`473:832`)

342×84, vertical, gap 8, padding 12, radio 15, fondo White.

- Título e importe del mes: DM Sans Bold 17/22
- “N DE M” y “RESTAN $…”: DM Sans Medium 11/14 *(ejemplo)*
- Track 318×8, fill Ink 12%, radio 4; fill Pink con ancho proporcional a las cuotas pagadas

### MonthRow — `Moni / MonthRow` (`36:358`)

342×44, horizontal, gap 12, padding 12, radio 15.

- Mes actual: fondo Lime, texto Ink
- Mes normal: fondo White, texto Ink
- Mes excedido: fondo `#FDE8EA`, monto y % en `#B5152C`
- Mes e importe: DM Sans Bold 16/20; porcentaje: DM Sans Bold 13/16

### CategoryRow

318×44, vertical, gap 4, padding 6 vertical. Nombre e importe DM Sans Bold 14/18; porcentaje DM Sans Medium 12/16. Track 318×6, Ink 12%, radio 3; fill Cobalt con ancho proporcional al %.

### PocketCard — `Moni / PocketCard` (`57:383`)

Ancho 342, radio 24, padding 16, gap 8, fondo White. Overline ExtraBold 11/14; monto Archivo Black 28/32; caption Medium 13/18 (Ink 72%, o Danger dark si hay pérdida). Swatch 12×12 a la izquierda del título. En el listado de Ahorros se ve un chevron a la derecha (vector; no se volcó el path). El de Colchón además tiene track 310×8 con fill Lime.

### Mensaje de error — `722:204`

Texto de error que usan los frames de error de cada página.

### Vacío en lista — `722:208`

Estado vacío de una lista.

### Fila subtotal — `722:210`

Fila de subtotal. El resumen de tarjeta ordenado por tipo es `724:94`.

---

## 6. Pantallas

### 6.1 Inicio v2 — `170:512` — aprobado el 24/11/2026

Frame 390×844, vertical, clip, fondo Cream.

1. StatusBar del sistema (el frame mide 44 px; en Android se respeta el inset del sistema).
2. Content `170:513`, en y=44, vertical, **gap 16**, padding superior 8 e inferior 88.
   1. **Saludo y ciclo** `187:657`, vertical, padding horizontal 24, gap 8. Saludo Archivo Black 28/30, “HOLA, {NOMBRE}.” en mayúsculas; el nombre es el nombre de pila de Google. Si no hay nombre, “HOLA.”. Debajo, píldora Ink con texto Cream DM Sans Bold 11/13: “NOVIEMBRE · CIERRA EL 26/11” *(ejemplo)*. No hay cabecera RATTI, punto, avatar, regla, sol ni sello japonés.
   2. **Saldo** `170:518`, usa el componente `Moni / Tarjeta de saldo v2` (`169:512`), ancho 342, margen 24, padding 16, gap 8, radio 20. Cobalt en los tres estados dentro del tope; Danger `#E0243A` cuando se pasó.
      - Encabezado “TE QUEDAN” o “TE PASASTE DEL TOPE”. Píldora Cream con ícono y palabra: Verde “VAS BIEN”, Naranja “ATENCIÓN”, Rojo “SALDO BAJO”, pasado “PASADO”. No depende solo del color.
      - Saldo principal Archivo Black 42/48, White. Es el neto disponible en estados normales; si se pasó, es el gasto menos el tope, sin signo negativo.
      - En estados normales, el “por día” es Archivo Black 22/26 en Lime y “por día hasta el dd/mm” DM Sans Medium 14/20 en White. Pasado: “Ya no queda margen hasta el dd/mm”.
      - Barra de 16 px de alto, riel de 10 px White al 28 %, fill White según lo que queda; marcas Lime de 2×16 px en 15 % y 25 %. Pasado: llena, sin marcas.
      - Pie DM Sans 12/16: “Usaste $X de $tope” y “QUEDA N %”; pasado: “Gastaste $X de $tope” y “N % DEL TOPE”. Montos y porcentajes salen de los datos reales de la planilla.
   3. **Tarjetas** `170:539`: título “TUS TARJETAS” Archivo Black 18/22; carrusel de tiles 252×94, gap 8, padding izquierdo 24. Visa Pink y Amex Tangerine; tocar una abre su detalle.
   4. **Últimos consumos** `170:558`: título Archivo Black 18/22. “VER TODOS” DM Sans Bold 12/14, chevron Cobalt 16×16 y área de toque de 48 px de alto. El frame del listado es `725:610`. Tres TxRow 342×71, gap 8; tocar “VER TODOS” abre el listado actual.
   5. **Tu cuenta** `714:625`, al final del scroll: título Archivo Black 18/22; botón blanco “SALIR DE RATTI”, ícono 18×18 y área de toque de 48 px. Debajo: “Ratti solo lee la planilla de Finni. No puede cambiar nada.” DM Sans Medium 12, Ink al 60 %. No se muestra el mail.
3. Cargando `170:714`: solo durante la primera carga sin datos. Mantiene los títulos de sección y muestra bloques skeleton donde van saludo, ciclo, saldo, tarjetas y consumos. Al refrescar con datos, se mantienen en pantalla y aparece la barra de 3 px de arriba.
4. TabBar con Inicio activo, superpuesta al contenido; mantiene las medidas comunes.

Confirmar salida: hoja desde abajo `180:1004`, con “¿CERRAR SESIÓN?”, explicación de que habrá que volver a entrar con Google y que la planilla no cambia, botones “Cerrar sesión” y “Quedarme”. El diseño posterior a salir está en `180:1104`.

### 6.2 Tarjetas — `476:707`

`476:657` no se programa. La pestaña usa el encabezado de Ahorros: «TARJETAS» Archivo Black 28/32, destello lima de 28 y regla de 2 px. El hero (`745:3466`, 342×110, radio 22) es un carrusel: margen 24, separación 8, la vecina asoma 16 px. Los puntos (`745:3473`) quedan 8 px debajo, centrados, gap 6. El activo mide 20×8 en Ink. El inactivo mide 8×8 en Ink al 30 %. A mitad del desliz (`746:1710`) los dos miden 14×8: el que se va al 65 % y el que entra al 50 %. Con una sola tarjeta (`792:1795`) el punto (`792:113`) es un círculo de 8 en Ink y no asoma vecina. Entrar por la tab bar abre la primera tarjeta de la planilla, en Resumen. El desliz es solo sobre el hero. Resumen, Consumos y Cuotas no se mueven, y la pestaña activa se mantiene al cambiar de tarjeta. Carga, sin sesión, error y tarjeta no encontrada (`724:635`, `724:702`, `724:769`, `724:836`) muestran el encabezado y un texto DM Sans Medium 13/18, sin hero.

El cuerpo (filas, cuotas, ordenar y vacíos) sigue `476:707`, `476:683`, `496:1134`, `724:94`, `724:379`, `724:466` y `724:533`.

### 6.2a Detalle Visa — Consumos — `476:657` — no programar

390×844, vertical, fondo Cream.

1. StatusBar.
2. NavHeader `37:312`, título “Visa” *(ejemplo)*.
3. Content `37:318` 390×714 en y=96. Vertical, **gap 8**, padding `0, 24, 88, 24`.
   - **VisaHero** 342×110, padding 16, gap 8, Pink, radio 22. Orbe White 30%, 88×88, en (270, −28).
     - Pastilla Ink 119×23, padding 5/10, radio 13, “VISA · SANTANDER” Bold 11/13, White *(ejemplo)*.
     - Totals horizontal, align bottom: “TOTAL A PAGAR” Medium 11/13 + `$487.320` Archivo Black 28/32 a la izquierda; “VENCIMIENTO” + “12/11” Archivo Black 22/26 a la derecha *(ejemplo)*.
   - Segments `37:330`, activo **Consumos** (fill Lime en Seg/Consumos 165×36).
   - TxList 342×466, vertical, gap 8. Seis filas *(ejemplo)*:
     - Jumbo · SUPER · HOY · $48.320 · badge Teal
     - Rappi · COMIDA FUERA · HOY · $12.450 · Pink
     - YPF · TRANSPORTE · AYER · $32.100 · Tangerine
     - Coto · SUPER · 8 NOV · $67.890 · Lime
     - Farmacity · SALUD · 8 NOV · $18.740 · Teal
     - Netflix · SUSCRIPCIONES · USD 15,99 · 7 NOV · $25.105 · badge **Cobalt**, inicial White
4. HomeIndicator + TabBar (en este frame la tab activa sigue siendo Inicio).

### 6.3 Detalle Visa — Cuotas — `37:412` — `figma/detalle-visa-cuotas.png`

Igual al anterior hasta el héroe y el segmented (aquí activo **Cuotas**).

- CuotaList 342×360, vertical, gap 8. Cuatro CuotaRow *(ejemplo)*:
  - TV Samsung · $85.400 · 2 DE 6 · RESTAN $341.600 · fill Pink 106/318 (2/6)
  - Notebook Lenovo · $62.150 · 4 DE 12 · RESTAN $497.200 · fill 106/318 (4/12)
  - Seguro del auto · $28.900 · 5 DE 12 · RESTAN $202.300 · fill 133/318 (5/12)
  - Mercado Libre · $45.200 · 1 DE 3 · RESTAN $90.400 · fill 106/318 (1/3)

TabBar: Inicio activa (se entra desde Inicio).

### 6.4 Historial — `37:508` — `figma/historial.png`

390×844, vertical, fondo Cream.

1. StatusBar.
2. Header `37:522` 390×48, padding 8/24. “HISTORIAL” Archivo Black 28/32, Ink. Destello Lime 28×28 a la derecha.
3. Regla 342×2, Ink, margen 24, en y=92.
4. Content `37:527` 390×716 en y=94. Vertical, **gap 16**, padding `8, 24, 88, 24`.
   - **ChartCard** 342×212, padding 16, gap 12, White, radio 22.
     - “GASTO VS TOPE” Archivo Black 18/22; “TOPE $1.300.000” Medium 11/14 a la derecha *(ejemplo)*.
     - Barras 310×120, horizontal, gap 16, align bottom. Cada barra 32 px de ancho, radio 8. Alturas *(ejemplo)*: Jun 102 Pink, Jul 114 Pink, Ago 98 Pink, Sep **120 Danger**, Oct 106 Pink, Nov **91 Cobalt**.
     - Labels JUN–NOV, Bold 11/14, Ink, gap 16, cada una ~38,3 px de ancho.
   - **MonthList** 342×304, vertical, gap 8. Seis MonthRow *(ejemplo)*:
     - Noviembre · $1.020.749 · 78% · fondo Lime (mes actual)
     - Octubre · $1.187.000 · 91% · White
     - Septiembre · $1.342.000 · 103% · `#FDE8EA`, monto y % `#B5152C`
     - Agosto · $1.098.000 · 84% · White
     - Julio · $1.280.000 · 98% · White
     - Junio · $1.145.000 · 88% · White
5. HomeIndicator + TabBar con **Historial** activo (círculo Lime en el icono de barras).

### 6.5 Historial — Noviembre — `37:594` — `figma/historial-noviembre.png`

1. StatusBar + NavHeader título “Noviembre” *(ejemplo)*.
2. Content `37:614` 390×714, gap **16**, padding `0, 24, 88, 24`.
   - **Hero** 342×118, padding `8, 16, 4, 16`, gap 4, **Cobalt**, radio 22.
     - Orbe Teal 100×100 en (260, −48); orbe Pink 64×64 en (296, 70).
     - Pastilla Lime 148×22, padding 5/10, radio 13, “NOVIEMBRE · CIERRA 26/11” Bold 10/12, Ink *(ejemplo)*.
     - `$1.020.749` Archivo Black 28/30, White *(ejemplo)*.
     - “de $1.300.000  ·  te quedan $279.251” Medium 12/16, White *(ejemplo)*.
     - Semáforo igual que en Inicio: track 310×8 White 28%, fill Lime 243, “Usaste …” White Medium 11/14 y “QUEDA 21,5%” Lime Bold 11/14. *(ejemplo)*
   - **CatsCard** 342×492, padding 4/12, White, radio 18. Once CategoryRow, fill de barra siempre Cobalt. Datos de ejemplo:

     | Categoría | Importe | % | Ancho del fill (px / 318) |
     |---|---|---|---|
     | Fijos | $312.400 | 24,0% | 76 |
     | Super | $198.450 | 15,3% | 49 |
     | Comida fuera | $87.320 | 6,7% | 21 |
     | Extraordinario | $85.400 | 6,6% | 21 |
     | Transporte | $72.640 | 5,6% | 18 |
     | Suscripciones | $68.235 | 5,2% | 17 |
     | Ocio | $54.180 | 4,2% | 13 |
     | Mascotas | $41.200 | 3,2% | 10 |
     | Casa/hogar | $38.900 | 3,0% | 10 |
     | Otros | $33.284 | 2,6% | 8 |
     | Salud | $28.740 | 2,2% | 7 |

3. HomeIndicator + TabBar Historial activo.

### 6.6 Ahorros v2 — `964:605` y detalles `964:685`, `964:741`, `964:797`, `964:868`

Reemplaza los frames `51:297`, `57:419`, `57:457` y `57:493`. Los estados Leyendo (`722:454`), Sin sesión (`722:376`), Error (`722:533`) y Sin datos (`722:689`) siguen como estaban.

Resumen `964:605`: héroe cobalto, radio 24, padding 16. «TOTAL A MERCADO» en lima, monto blanco Archivo 28. Línea «US$… a mercado · US$… a costo» Medium 12 al 85 % de blanco. Pastilla lima «+$… este mes» y «N meses seguidos sumando» solo si los movimientos lo permiten. Banner rosa de hito (una vez) y banner lima de sin asignar si sobra USDC. «TUS METAS» y grilla de tiles de 167, gap 8, radio 16, padding 12. Colores en orden fijo: Teal, Pink, Tangerine, Lime, Cobalt, y vuelve a empezar. Casa no tiene barra. Gustos dice «Fondo sin meta» y no tiene barra.

Colchón `964:685`: hero del color de la meta, avatar blanco de 40, monto Archivo 34, barra de 12 con relleno Ink, chips 25/50/75/100. El más alto alcanzado dice «LISTO». «A ESTE RITMO», «DÓNDE ESTÁ» y «APORTES» solo con datos reales.

Casa `964:741`: hero sin barra. Costo y resultado. «N papeles · 100% a Casa». La línea «Los lotes y la comisión no están en los datos.» queda, como en el frame.

Dólares `964:797`: hero lima, tiles de los cinco fondos y «TC USD».

Fondo `964:868`: solo el hero. Sin «a este ritmo».

La serie de 6 barras del total a mercado no está en la planilla. La captura de ejemplo la dibuja con las alturas del frame. En la app, con la planilla, no se inventa.

Componentes: Hito chip `965:109`, Hero de meta `965:114`, Meta tile `965:195`, Banner `965:246`, Fila de aporte `965:259`.

### 6.6 anterior — Ahorros — `51:297` — `figma/ahorros.png`

1. StatusBar.
2. Header `51:321` 390×48, padding 8/24, gap 8. “AHORROS” Archivo Black 28/32 + destello Lime 28×28 (junto al título, no pegado al borde).
3. Regla 342×2, Ink.
4. Content `51:313` 390×716, gap **16**, padding `8, 24, 88, 24`.
   - **Hero** 342×134, padding 16, gap 8, White, radio 24.
     - “TOTAL A MERCADO” ExtraBold 11/14
     - `$3.237.000,77` Archivo Black 28/32 *(ejemplo)*
     - “USD 1.204,22 a mercado” y “USD 1.235,00 a costo” Medium 13/18, Ink 72% *(ejemplo)*
   - **Pocket/Colchón** 342×134, White, radio 24, padding 16. Swatch Teal 12×12. “COLCHÓN” / “67,3%” ExtraBold 11/14. `$1.346.378` Archivo Black 28/32. “de $2.000.000” Medium 13/18 Ink 72%. Track 310×8, fill Lime **209** px (≈67,4%). Chevron a la derecha. *(ejemplo)*
   - **Pocket/Casa** 342×118. Swatch Pink. “CASA · VOOG”. Porcentaje y caption en `#B5152C`: “−3,7%”, “−USD 30,78 (−3,7%) vs costo USD 835”. Monto “USD 804,22”. Sin track. *(ejemplo)*
   - **Pocket/Dólares** 342×118. Swatch Lime. “DÓLARES · USDC”. “USDC 400”. “Sin asignar 400 · 5 objetivos” Ink 72%. *(ejemplo)*
5. HomeIndicator + TabBar con **Ahorros** activo (círculo Lime en la billetera).

### 6.7 Ahorros — Colchón — `57:419` — `figma/ahorros-colchon.png`

NavHeader título “Colchón”. Content gap 16, padding `8, 24, 88, 24`.

- Card 342×154, White, radio 24, padding 16. Overline “COLCHÓN” y “67,3%”. Monto `$1.346.378`. Caption “de $2.000.000  ·  faltan $653.622” Ink 72%. Track 310×8, fill Lime 209. “100% de los pesos” Ink 72%. *(ejemplo)*
- Card “DÓNDE ESTÁ” 342×108, radio 24, padding 16. Banco “Carrefour Banco” Archivo Black 22/28. “Fondo de emergencia · actualizado 09/11” Medium 13/18 Ink 72%. *(ejemplo)*
- Bloque “MOVIMIENTOS”: overline ExtraBold 11/14 + fila 342×68, radio 15, padding 12, White. “Ajuste de saldo” / `$1.346.378` Bold 17/22; “09/11  ·  Saldo inicial” Medium 13/18 Ink 72%. *(ejemplo)*

TabBar: Ahorros activo.

### 6.8 Ahorros — Casa — `57:457` — `figma/ahorros-casa.png`

NavHeader “Casa”. Una sola card 342×300, White, radio 24, padding 16, gap 8. *(todo ejemplo)*

- “CASA · VOOG” y “−3,7%” en `#B5152C`, ExtraBold 11/14
- “USD 804,22” Archivo Black 28/32
- “a mercado  ·  USD 79,31 cierre 10/11” Medium 13/18 Ink 72%
- Fila COSTO “USD 835,00” Bold 17/22 (Ink) vs RESULTADO “−USD 30,78” Bold 17/22 (`#B5152C`)
- “10,140188176 papeles  ·  100% a Casa”
- “Sin meta fija  ·  plan USD 50/mes”
- Tres lotes Medium 11/16 Ink 72%: “13/10  ·  2,703327171 @ 86,56”, “04/11  ·  4,892103972 @ 81,56”, “06/11  ·  2,544757033 @ 78,20”
- “USD 1 de comisión en cada compra (USD 3 en total)”

### 6.9 Ahorros — Dólares — `57:493` — `figma/ahorros-dolares.png`

NavHeader “Dólares”. Content **gap 8**, padding `8, 24, 88, 24`.

- Card “sin asignar” 342×112, **fondo Lime**, radio 24, padding 16. “DÓLARES · USDC” ExtraBold 11/14. “USDC 400” Archivo Black 28/32. “Sin asignar  ·  listo para una meta” Medium 13/18 Ink 72%. *(ejemplo)*
- Cinco GoalRow, White, radio 15, padding 12, gap 8. El componente `49:297` no tiene barra de progreso.
  - Muelas y Anteojos: “US$0,00 · meta no disponible”, con “SIN META”.
  - Focus: “US$0,00 · meta US$1.500,00”. Electrodomésticos: “US$0,00 · meta US$2.000,00”. El archivo les pone “SIN META” igual. La app omite el rótulo cuando la meta existe.
  - Gustos: “US$0,00 · fondo, sin meta”, con “FONDO”.
- Nota FX: “TC USD $1.500.” Medium 11/16. El frame sin tipo de cambio es `722:869` y dice “Tipo de cambio no disponible.” *(ejemplo)*

TabBar: Ahorros activo.

### 6.10 Sobra del sueldo — Inicio `170:512`, detalle `310:741`

Diseño aprobado el 29/11/2026. La tarjeta «Ratti / Tarjeta Sobra del sueldo» es el componente `309:658`; sus seis variantes se documentan en `311:817`. Va debajo de la tarjeta azul del Inicio, sin agrandarla. Se toca para abrir el detalle.

- Tarjeta: fondo Ink, radio 20, padding 16, gap 8; etiqueta DM Sans Bold 11, monto Archivo Black 40, descripción DM Sans 13. La barra muestra Visa (Pink), Amex (Tangerine), vivienda (Teal) y sobrante (Lime), con leyenda y pie navegable.
- Variantes: normal, cambio de ciclo, día de cobro, en rojo, sin sueldo y cargando. El estado sin sueldo muestra «Falta tu sueldo»; si falta otro dato necesario, no se muestra un monto calculado.
- Detalle `310:741`: NavHeader «Sobra del sueldo»; resumen; cuenta del sueldo siguiente con consumos del ciclo actual; cuenta del sueldo anterior con resumen cerrado, vivienda, efectivo/débito/transferencias y reintegros. Márgenes 24, separación de secciones 16, filas blancas y tab bar flotante.
- Los importes y textos con fechas de Figma son ejemplos. Se leen de la planilla; no se estiman impuestos sobre consumos en dólares ni se incluyen ingresos de ARQ.

---

### 6.11 Login — página `179:657`

Pantalla completa, sin tab bar. Fondo Cream. El contenido arranca debajo de la barra de estado del sistema: en Figma mide 44 px y no se dibuja. Padding horizontal 24, superior 32, inferior el máximo entre 40 y el inset de navegación. Gap 16. El bloque de abajo (aviso, botón y pie) queda al fondo.

- Logo `179:664`, 220×86,5.
- Título Archivo Black 34 / interlineado 1,08: «TU PLATA DEL MES, DE UN VISTAZO.»
- Bajada DM Sans Medium 16 / 1,4, Ink al 80%.
- Aviso `179:691`: fondo White, borde Ink de 2, radio 16, padding 16, ícono 28, título DM Sans Bold 13 con tracking 0,52, cuerpo 14 / 1,4 en Ink al 80%. Figma usa DM Sans Regular en el cuerpo. El repo no tiene ese corte, así que se dibuja con Medium.
- Botón Google `179:674` (normal) y `179:681` (entrando), en el set `179:673`: alto 48, radio full, fondo White, borde 1 `#747775`, G de 20 sin teñir, texto Roboto Medium 14/20 `#1F1F1F`. En Android, Roboto es `FontFamily.SansSerif`. El texto es «Continuar con Google». Entrando cambia a «Entrando…» y suma un arco de 18.
- Reintentar `179:741`: fondo Cobalt, texto White, DM Sans Bold 15, alto 48, radio full.
- Pie DM Sans Medium 12 / 1,4, Ink al 60%, centrado.

| Estado | Node | Aviso | Botón |
|---|---|---|---|
| Bienvenida | `180:666` | Solo mira, no toca nada | Continuar con Google |
| Entrando | `180:709` | El mismo | Entrando… |
| Error | `180:752` | No pudimos entrar | Reintentar |
| Sin conexión | `180:790` | No hay internet | Reintentar |
| Cancelado | `180:828` | No entraste todavía | Continuar con Google |
| Sin permiso | `180:871` | Google no dio el permiso | Continuar con Google |
| Después de salir | `180:1104` | Cerraste sesión | Continuar con Google |

Arranque con sesión `180:657`: la leyenda gris es una nota de diseño, no es UI. No se suma otro splash. Con cuenta guardada se va al esqueleto de Inicio (`170:714`), con tab bar. Tu cuenta `714:625` y la confirmación `180:1004` ya estaban en el Inicio.

## 7. Inventario de frames

| Pantalla o componente | Node id | Tamaño |
|---|---|---|
| Inicio v2 | `170:512` | 390×844 |
| Inicio — VER TODOS | `725:610` | listado |
| Inicio — leyendo | `725:810` | 390×844 |
| Inicio — sin sesión | `725:877` | 390×844 |
| Inicio — vacío | `725:461` | 390×844 |
| Inicio — error | `725:94` | 390×844 |
| Inicio — aviso al actualizar | `725:313` | 390×844 |
| Sobra del sueldo · Detalle | `310:741` | 390×844 |
| Ratti / Tarjeta Sobra del sueldo | `309:658` | seis estados |
| Estados de Sobra del sueldo | `311:817` | lámina |
| Inicio — pasado del tope | `170:613` | 390×844 |
| Inicio — cargando | `170:714` | 390×844 |
| Inicio — tu cuenta | `714:625` | sección |
| Cerrar sesión — confirmación | `180:1004` | hoja |
| Moni / Tarjeta de saldo v2 | `169:512` | cuatro estados |
| Tarjeta — Resumen | `476:707` | 390×844 |
| Tarjeta — Resumen ordenado por tipo | `724:94` | 390×844 |
| Tarjeta — Consumos | `476:657` | 390×844 |
| Tarjeta — Cuotas | `476:683` | 390×844 |
| Tarjeta — leyendo | `724:635` | 390×844 |
| Tarjeta — sin sesión | `724:702` | 390×844 |
| Tarjeta — error | `724:769` | 390×844 |
| Historial | `37:508` | 390×844 |
| Historial — Noviembre | `37:594` | 390×844 |
| Ahorros | `964:605` | 390×844 |
| Ahorros — Colchón | `964:685` | 390×844 |
| Ahorros — Casa | `964:741` | 390×844 |
| Ahorros — Dólares | `964:797` | 390×844 |
| Ahorros — Fondo | `964:868` | 390×844 |
| Ahorros — Dólares sin tipo de cambio | `722:869` | 390×844 |
| Ahorros — leyendo | `722:454` | 390×844 |
| Ahorros — sin sesión | `722:376` | 390×844 |
| Ahorros — error | `722:533` | 390×844 |
| Ahorros — aviso al actualizar | `722:612` | 390×844 |
| Ahorros — sin datos | `722:689` | 390×844 |
| Historial — leyendo | `723:302` | 390×844 |
| Historial — sin sesión | `723:382` | 390×844 |
| Historial — vacío | `723:94` | 390×844 |
| Historial — error | `723:461` | 390×844 |
| Foundations | `37:801` | 780×1510 |
| Moni / TabBar | `36:298` | variante 239×67, cuatro ítems |
| Moni / CardTile | `26:264` | variante 252×94 |
| Moni / TxRow | `26:279` | variante 342×71, con ícono de categoría |
| Moni / TxRow Etiqueta | `473:781` | 342×71, pastilla + ícono de categoría |
| Ratti / Icono de categoría | `1003:125` | 12 variantes, círculo 46 |
| Íconos por categoría · #45 | `1003:6114` | referencia de colores |
| Moni / NavHeader | `36:315` | 390×52 |
| Moni / StatusBar | `36:375` | 390×44 |
| Moni / SegmentedControl | `473:759` | variante de 3, 342×44 |
| Moni / CuotaRow | `473:832` | 342×84 |
| Moni / MonthRow | `36:358` | 342×44 |
| Moni / CategoryRow | `36:351` | 342×44 |
| Moni / ChartBar | `36:371` | 32×(variable) dentro de 144×120 |
| Moni / GoalRow | `49:297` | varias alturas |
| Moni / PocketCard | `57:383` | 342×118 o 134 |
| Mensaje de error | `722:204` | componente |
| Vacío en lista | `722:208` | componente |
| Fila subtotal | `722:210` | componente |
| Login · Bienvenida | `180:666` | 390×844 |
| Login · Entrando | `180:709` | 390×844 |
| Login · Error | `180:752` | 390×844 |
| Login · Sin conexión | `180:790` | 390×844 |
| Login · Cancelado | `180:828` | 390×844 |
| Login · Sin permiso | `180:871` | 390×844 |
| Arranque con sesión | `180:657` | nota, no es una pantalla más |
| Después de salir | `180:1104` | 390×844 |
| Logo de acceso | `179:664` | 220×86,5 |
| Google / Continuar | `179:673` | 342×48 |
| Login / Aviso | `179:691` | 342 de ancho |

---

## 8. Límites de esta lectura

Relecturas de solo consulta el 18 y el 24 de noviembre de 2026, y de las páginas el 4 de diciembre de 2026. No se modificó el archivo.

- `get_metadata` y `get_screenshot` de Foundations (`37:801`): cada swatch se llama con su hex (`#f8f4eb`, `#101013`, `#2c3cfa`, `#ff6fba`, `#dfff42`, `#ff9c50`, `#72e6ec`, `#ffffff`, `#e0243a`).
- `get_variable_defs` en Foundations (`37:801`) y en TabBar (`36:298`) devolvió `{}`. No hay variables ligadas a esos nodos.
- `get_design_context` del bloque de tipo (`37:842`): Archivo Black Regular 22/26, DM Sans Bold 17/22, DM Sans Medium 13/18 (`opsz` 14), DM Sans ExtraBold 11/14 (`opsz` 14). Es una muestra de las familias. La escala completa de la sección 2 sale de las pantallas.
- `get_design_context` de TabBar (`36:298` y la variante `36:299`): píldora blanca, trazo `#101013` de 1,5, padding 12 horizontal y 10 vertical, gap 12, radio 100, ítem activo 44×44 en `#dfff42`, iconos 22×22. El código generado traduce la sombra a `drop-shadow: 0 6px 9px rgba(16,16,19,0.14)`: el color es `#101013` al 14% (`#10101324`) y el blur de CSS queda en la mitad del blur de Figma. El efecto del archivo es blur **18**, offset **(0, 6)**, spread **0**.
- Los SVG de casa, billetera y barras se exportaron de ese nodo. Trazo 1.83333, caps y joins redondos, color `#101013`. No se extrajeron el chevron atrás ni el de los bolsillos.
- Las medidas de las pantallas existentes (sección 6) vienen de la lectura del 18/11; Inicio v2 y sus estados se leyeron directamente el 24/11.
- En Ahorros y sus detalles, el home indicator no reportó opacidad 30% (en el resto sí).
- En la tile Amex de Inicio el campo Banco está vacío.
- El 11/12/2026 se leyeron `1003:125`, `1003:6114`, `26:279`, `473:781`, `170:512`, `725:610`, `476:707`, `724:94`, `975:1910` y `975:2224`. `get_variable_defs` de `1003:125` devolvió `{}`. El círculo de la fila es el ícono de categoría.

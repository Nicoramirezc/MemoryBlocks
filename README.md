# Bloques de memoria (Memory Block)

Mini proyecto de Fundamentos de Programación Orientada a Eventos (Grupo 01), Programa de Ingeniería de Sistemas, Universidad del Valle, sede Meléndez. Docente: Paola J. Rodriguez Carrillo. Diciembre de 2026.

Es una aplicación de escritorio en Java y JavaFX que implementa el juego de bloques de memoria. El jugador voltea dos bloques por turno y debe encontrar todas las parejas. La partida se puede guardar en un archivo binario y continuar después de cerrar la aplicación.

## Integrantes

| Nombre | Código | Usuario de GitHub | Correo institucional |
|---|---|---|---|
| Angela Maria Zuñiga Obando | 2342147 | AngelaZuniga1 | zuniga.angela@correounivalle.edu.co |
| Nicolas Andres Ramirez Correa | 2415510 | Nicoramirezc | nicolas.andres.ramirez@correounivalle.edu.co |

## 1. Qué necesitas instalar

| Herramienta | ¿Obligatoria? | Para qué |
|---|---|---|
| IntelliJ IDEA (Community) | Sí, recomendada | Editor principal, con Java, Maven y JavaFX integrados |
| JDK 17 | Solo si usas VS Code | IntelliJ lo descarga automáticamente |
| Maven | No | El proyecto trae el wrapper `mvnw` y `mvnw.cmd` |
| JavaFX | No | Maven descarga la versión 21.0.6 |

## 2. Maven y JavaFX

No hace falta instalarlos.

- Maven: usa el wrapper del proyecto. En Windows es `.\mvnw.cmd` y en Linux o macOS es `./mvnw`.
- JavaFX: el `pom.xml` la descarga automáticamente.

## 3. Importar el proyecto en IntelliJ

1. En la pantalla de bienvenida, haz clic en "Get from VCS", o usa `File → New → Project from Version Control...`.
2. Pega la URL del repositorio: `https://github.com/AngelaZuniga1/MemoryBlock.git`
3. Elige una carpeta de destino y haz clic en "Clone".
4. IntelliJ abre el proyecto como Maven. Espera a que termine de importar las dependencias.

Por consola o en VS Code también puedes clonarlo con `git clone https://github.com/AngelaZuniga1/MemoryBlock.git` o descargar el ZIP desde GitHub.

## 4. Configurar el JDK 17

### IntelliJ IDEA

No tienes que hacer nada. IntelliJ detecta o descarga el JDK 17 al abrir el proyecto. Para verificarlo o cambiarlo, ve a `File → Project Structure... → Project` y revisa que en SDK aparezca 17.

### VS Code

En VS Code el JDK 17 se instala y se configura a mano.

1. Instala Amazon Corretto 17 desde PowerShell:

```powershell
winget install Amazon.Corretto.17
```

También puedes descargar el `.msi` desde <https://docs.aws.amazon.com/corretto/latest/corretto-17-ug/downloads-list.html>.

2. Instala la extensión de Java: con `Ctrl + Shift + X` busca Extension Pack for Java (Microsoft) y pulsa "Install".

3. Apunta VS Code al JDK 17. Con `Ctrl + Shift + P` ejecuta `Java: Configure Java Runtime` y en "JDK for the project" elige tu Corretto 17. Otra opción es fijarlo en `.vscode/settings.json`:

```json
{
  "java.configuration.runtimes": [
    {
      "name": "JavaSE-17",
      "path": "C:\\Program Files\\Amazon Corretto\\jdk17.0.20_12",
      "default": true
    }
  ]
}
```

4. Verifica la instalación:

```powershell
java -version
.\mvnw.cmd -version
```

Ambos comandos deben mostrar `Java version: 17...`.

## 5. Ejecutar el programa

### IntelliJ IDEA

1. Abre `src/main/java/com/example/memoryblock/Launcher.java`.
2. Haz clic en el triángulo verde junto a `main` y elige "Run 'Launcher.main()'".

Si aparece `JavaFX runtime components are missing`, abre el panel Maven (el icono con una M) y ejecuta `Plugins → javafx → javafx:run`.

### VS Code

1. Usa `File → Open Folder...` y selecciona la carpeta del proyecto.
2. Abre `Launcher.java` y haz clic en "Run" sobre `main`.

Si aparece `JavaFX runtime components are missing`, abre el panel Maven (el icono con una M) y ejecuta `Plugins → javafx → javafx:run`.

### Por consola

En Windows:

```powershell
.\mvnw.cmd clean javafx:run
```

En Linux o macOS:

```bash
./mvnw clean javafx:run
```

Usa `javafx:run` y no `java -jar`, porque así Maven configura el module-path de JavaFX.

## 6. Ejecutar las pruebas

### IntelliJ IDEA

Haz clic derecho en `src/test/java` y elige "Run 'All Tests'".

Si no funciona con los botones de ejecución, ve a la barra lateral derecha, abre el panel Maven (el icono con una M), expande Lifecycle y haz doble clic en `test`.

Si aparece `IllegalAccessError`, ve a `Settings → Build, Execution, Deployment → Build Tools → Maven → Runner` y activa "Delegate IDE build/run actions to Maven".

### VS Code

Abre Testing en la barra lateral (el icono de probeta) y elige "Run All Tests", o usa "Run Test" encima de la clase o del método. Si falla por módulos, abre el panel Maven y ejecuta `Lifecycle → test`.

### Por consola

En Windows:

```powershell
.\mvnw.cmd test
```

En Linux o macOS:

```bash
./mvnw test
```

## 7. Cómo jugar

1. Elige el nivel en el `ComboBox` y pulsa "Nueva partida".
2. Pulsa dos bloques ocultos. Si los símbolos coinciden, quedan visibles. Si no, se ocultan después de un segundo.
3. El contador de intentos sube cada vez que volteas el segundo bloque.
4. Ganas cuando descubres todas las parejas. El mensaje final muestra el total de intentos.
5. "Guardar partida" solo se habilita entre intentos, cuando no hay una selección pendiente ni una pausa activa.
6. "Continuar partida" recupera de `partida.dat` el tablero guardado, con el nivel, los símbolos, las parejas encontradas y los intentos.

### Niveles

| Nivel | Tablero | Bloques | Parejas |
| :--- | :---: | :---: | :---: |
| Fácil | 2 × 4 | 8 | 4 |
| Intermedio | 4 × 4 | 16 | 8 |
| Avanzado | 4 × 6 | 24 | 12 |

## 8. Arquitectura (MVC)

- Modelo (`src/main/java/com/example/memoryblock/model/`):
  - `MemoryBlockModel` contiene el estado y las reglas del juego e implementa `Serializable`.
  - `GameStorage` guarda y recupera la partida con `ObjectOutputStream` y `ObjectInputStream`. Usa try con recursos y valida el tipo y el estado del objeto leído.
- Vista (`src/main/resources/com/example/memoryblock/view/memoryblock-view.fxml`): interfaz en FXML con un `ComboBox`, botones, etiquetas y un `GridPane` para el tablero. Su diseño visual se hizo con ayuda de IA. La conexión con el controlador la hizo el equipo.
- Controlador (`src/main/java/com/example/memoryblock/controller/MemoryBlockController.java`): atiende los eventos de JavaFX, actualiza la vista y usa `PauseTransition` para ocultar las parejas que no coinciden.

La lógica del juego no depende de JavaFX. El controlador solo convierte los clics y los temporizadores en llamadas al modelo.

## 9. Guardar y continuar

- Se conserva una sola partida en `partida.dat`, y cada guardado reemplaza el anterior.
- El estado serializado incluye el nivel, el símbolo de cada bloque en su posición, las parejas encontradas y el número de intentos.
- Al continuar se reconstruye el mismo tablero: las parejas encontradas se muestran y los demás bloques quedan ocultos.
- Si el archivo no existe, la aplicación muestra "No hay una partida guardada."
- Si el archivo está dañado, no es del tipo esperado o su estado no es válido, la aplicación informa el error y se puede iniciar una partida nueva.

## 10. Responsabilidades del equipo

| Integrante | Responsabilidad principal | Evidencia |
|---|---|---|
| Angela Maria Zuñiga Obando | Modelo del juego y persistencia binaria | `MemoryBlockModel.java`, `GameStorage.java`, `MemoryBlockModelTest.java`, `GameStorageTest.java` |
| Nicolas Andres Ramirez Correa | Controlador, conexión de la vista con el controlador (`fx:id` y eventos) y eventos de JavaFX | `MemoryBlockController.java`, `MemoryBlockApplication.java` |
| Angela y Nicolas | Diseño del estado guardado, pruebas de integración y revisión del informe | Sección de pruebas de este README |

## 11. Resultado de las pruebas mínimas

| Caso | Qué se probó | Resultado |
|---|---|---|
| P01, parejas y niveles | Cada nivel duplica sus símbolos, cada tablero se puede completar, se ignoran los clics repetidos y el tercer clic durante la pausa. | 5 pruebas automatizadas aprobadas en `MemoryBlockModelTest`. |
| P02, recuperación tras reiniciar | Guardar una partida con una pareja encontrada, recuperarla y conservar nivel, símbolos, parejas e intentos. | Aprobada en `GameStorageTest.guardaYRecuperaPartida`, con escritura y lectura reales en disco. |
| P03, archivos problemáticos | Continuar sin archivo, con un archivo inválido y con un objeto de otro tipo. | 3 pruebas automatizadas aprobadas en `GameStorageTest`. |

`mvn test` terminó con 9 pruebas, 0 fallos y 0 errores. La aplicación también arranca con `javafx:run` sin errores de carga del FXML.

## 12. Uso de inteligencia artificial

La IA se usó solo para el diseño visual de `memoryblock-view.fxml`: la distribución, los estilos y la apariencia de la interfaz. No se usó para conectar la vista con el resto de la aplicación.

## Estado actual

- Maven, JavaFX 21.0.6 y JDK 17.
- Módulos JPMS configurados para `com.example.memoryblock`.
- Los tres niveles, con sus reglas de volteo y pausa.
- Guardado y recuperación binaria de la partida.
- 9 pruebas automatizadas aprobadas.
- Interfaz FXML que se ejecuta con `mvn javafx:run`.
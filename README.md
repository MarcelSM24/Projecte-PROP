# Gestió d'Enquestes i Anàlisi de Clústers

Aquest projecte és una aplicació d'escriptori desenvolupada en Java per a la gestió d'enquestes i l'anàlisi de dades mitjançant algorismes de clustering. Ha estat desenvolupat com a part de l'assignatura de Projecte de Programació (PROP) a la FIB - UPC.

## Funcionalitats Principals

*   **Gestió d'Enquestes**: Creació, modificació i eliminació d'enquestes i preguntes.
*   **Gestió de Respostes**: Importació de respostes des de fitxers CSV.
*   **Anàlisi de Dades**: Implementació d'algorismes de clustering per agrupar respostes similars:
    *   **K-Means** (basat en centroides)
    *   **K-Medoids** (basat en medoides/elements reals)
*   **Visualització**: Interfície gràfica per configurar els paràmetres dels algorismes i visualitzar els resultats, incloent la mètrica de qualitat *Silhouette*.

## Autors

Aquest projecte ha estat desenvolupat per:

*   **Marcel Sanz Magnusson**
*   **Pol Ormad**
*   **Victor Salinas**
*   **Carles Ramon Fortuny**

## Requisits

*   Java JDK 21 o superior.

## Instruccions d'Ús

El projecte utilitza **Gradle** com a sistema de construcció. Assegura't de tenir permisos d'execució per al fitxer `gradlew` (`chmod +x gradlew` en Linux/Mac).

### Executar l'aplicació

Per compilar i executar l'aplicació:

```bash
./gradlew run
```

### Executar els tests

Per passar la bateria de tests unitaris:

```bash
./gradlew test
```

### Generar l'executable JAR

Per generar un fitxer `.jar` executable (es guardarà a `build/libs/`):

```bash
./gradlew jar
```

### Generar la documentació (Javadoc)

Per generar la documentació del codi font (es guardarà a `build/docs/javadoc/`):

```bash
./gradlew javadoc
```

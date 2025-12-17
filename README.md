# Guía de Uso del Framework Karate

Este proyecto utiliza el framework Karate para pruebas de API. El proyecto está estructurado en Java, JavaScript y Maven.

> [!IMPORTANT]
> Repositorio del Framework de Pruebas Automatizadas BE - Karate :link: [link](https://github.com/pacifico-seguros-org/frameworkpruebasautomatizadas-be-pilotokarate)

> [!NOTE]
> :movie_camera: Capacitación Framework Automatización BE - Karate :link: [link](https://pacificocia.sharepoint.com/:v:/r/sites/teamqa/Shared%20Documents/General/Gesti%C3%B3n%20de%20Conocimientos/Automatizaci%C3%B3n/Automatizaci%C3%B3n%20BE/Framework%20Karate/Introducci%C3%B3n%20Framework%20BE%20(Karate).mp4?csf=1&web=1&e=W9qIc4)

> [!TIP]
> Usa Copilot [aqui](https://github.com/Wiki-Pacifico/DevSecOps-PGA/wiki/GENAI-%E2%80%90-Copilot-QA-Backend) el manual.

## Estructura del Proyecto

La estructura del proyecto es la siguiente:
```txt
frameworkpruebasautomatizadas-be/
├── .github/
│   ├── workflows/
│   │   ├── integration-tests.yml
│   │   └── certification-tests.yml
│   └── CODEOWNERS
├── src/
│   └── test/
│       ├── java/
│       │   ├── karate/
│       │   │   ├── runner/
│       │   │   │   └── TestRunner.java
│       │   │   ├── util/
│       │   │   │   ├── Uploader.java
│       │   │   │   └── Cucumber.java
│       │   ├── resources/
│       │   │   ├── features/
│       │   │   │   ├── Token.feature
│       │   │   │   └── Request.feature
│       │   │   ├── request/
│       │   │   │   └── Resource.json
│       │   │   └── config.properties
│       │   └── karate-config.js
│       └── logback-test.xml
├── target/
│   └── karate-reports/
│       └── cucumber.json
├── pom.xml
├── .gitignore
└── README.md
```
| Directorio/Archivo   | Descripción                                                                |
| -------------------- | -------------------------------------------------------------------------- |
| `.github/workflows`  | Flujos de trabajo para integración continua con GitHub Actions             |
| `karate/runner`      | Contiene el archivo TestRunner.java para ejecutar las pruebas con JUnit.   |
| `karate/util`        | Clases utilitarias para soporte en pruebas                                 |
| `resources/features` | Archivos .feature que definen los escenarios de prueba en formato Gherkin. |
| `resources/request`  | Archivos JSON para datos de entrada o esquemas                             |
| `karate-config`.js   | Configuración de entornos (integración, certificación, producción).        |
| `pom.xml`            | Archivo de configuración de Maven con dependencias del proyecto.           |
| `.gitignore`         | Define archivos y carpetas a ignorar por Git.                              |
| `README.md`          | Documentación del proyecto con instrucciones de uso y configuración.       |

## Configuración de entornos

  En el archivo `karate-config.js` se encuentran las configuraciones de los entornos de integración, certificación y producción.

  ```javascript
  function fn() {
      var env = karate.env; 
      if (!env) {
          env = 'integracion'; 
      }
  
      var config = { 
          tokenUrl: 'https://servicewapdigitaldes0100.azurewebsites.net',
        
      };

      if (env == 'integracion') {
          config.tokenUrl = 'https://servicewapdigitalcrt0100.azurewebsites.net',
     
      }

      if (env == 'certificacion') {
          config.tokenUrl = 'https://servicewapdigitalcrt0100.azurewebsites.net',
     
      }
      
      if (env == 'produccion') {
          config.tokenUrl = 'https://servicewapdigitalprd0100.azurewebsites.net';

      }
      
      return config;
  }
  ```

## Ejecución de Pruebas

Los escenarios de prueba se definen en los archivos `.feature` en el directorio `src/test/java/resources/features`. Cada escenario está etiquetado con una etiqueta única para su fácil identificación y ejecución.

Por ejemplo, para ejecutar el escenario de prueba etiquetado con `@TokenTest`, use el siguiente comando:

Para Windows/Linux/Mac:

```bash
# Ejecución por Tags
mvn test -Dkarate.options="--tags @TokenTest"

# Ejecución por Tags Windows
mvn test --% -Dkarate.options="--tags @TokenTest"

# Ejecución por entornos
mvn test -Dkarate.options="--tags @TokenTest" -Dkarate.env="certificacion"

# Ejecución y subida a qmetry 
mvn test -Dkarate.options="--tags @TokenTest" -Dkarate.task="TEST-2208"
```

> [!NOTE]
> Para usuarios de Windows que utilicen PowerShell como terminal, se recomienda el uso de `--%`.  
> En caso contrario, se sugiere utilizar el CMD para evitar problemas con el manejo de parámetros.

## Cucumber Uploader

```bash
mvn test -Dkarate.task="<IssueId>"
```

Para ejecutar el ciclo de pruebas en QMetry, es necesario configurar los parámetros en el archivo `config.properties` y establecer ciertas opciones en la consola.

| Campos                                                                   | Descricón                                                                | Por Defecto |
| ------------------------------------------------------------------------ | ------------------------------------------------------------------------ | ----------- |
| [APIKEY](https://id.atlassian.com/manage-profile/security/api-tokens)    | Token de acceso a Jira                                                   | -           |
| EMAIL                                                                    | Correo asociado a su cuenta de Jira                                      | -           |
| [ACCOUNT_ID](https://innovacionpacifico.atlassian.net/rest/api/3/myself) | ID del su perfil en Jira                                                 | -           |
| PROJECT_ID                                                               | Indicar el ID del project en JIRA                                        | -           |
| COMPONENT                                                                | Nombre del componente (API/Microservicio)                                | -           |
| QUARTER                                                                  | Indicar el quarter actual a trabajar                                     | Q1          |
| SPRINT                                                                   | Nombre exacto del sprint en Jira                                         | Sprint 1    |
| SQUAD                                                                    | Nombre del equipo asignado                                               | -           |
| AMBIENTE                                                                 | Ambiente de ejecución (opciones: Integration, Certification, Production) | Integration |
| PRIORITY                                                                 | Prioridad del ciclo                                                      | Medium      |

> [!NOTE]
> - Si un campo tiene un valor por defecto y no necesitas modificarlo, no es necesario incluirlo en config.properties.
> - Define un campo solo si deseas personalizar su valor (ejemplo: cambiar "Q1" por "Q2").
> - Incluir un campo con su valor por defecto no afecta la funcionalidad, pero es innecesario.
> - Si usas una versión inferior a **2.1.1**, se recomienda copiar todo el directorio Utils, actualizar TestRunner y copiar config.properties.

Si deseas solo ejecutar la subida de los resultados, agrega el siguiente codigo en TestRunner.
```java
@Test
void uploader() {
    File file = new File("./target/karate-reports/cucumber.json");
    try {
        String cucumberJson = new String(Files.readAllBytes(file.toPath()));
        new Uploader(cucumberJson);
    } catch (Exception e) {
        throw new Error("[ERROR] "+e.getMessage());
    }
}
```

> [!IMPORTANT]
> Asegúrate de ejecutar el comando correcto según tu necesidad, ya que puede variar:

```bash
# Ejecutar pruebas
mvn -Dtest=TestRunner#testParallel test <OTHER-OPTIONS>

# Ejecutar la subida unicamente
mvn -Dtest=TestRunner#uploader test -Dkarate.task="TEST-2208"
```

## Requerido en Github

Al subir tu automatización al repositorio correspondiente, asegúrate de:

1. Eliminar o dejar vacío los campos APIKEY y EMAIL en config.properties.
2. Completar el ACCOUNT_ID

> [!WARNING]
> Si no cumples con estas reglas, tu Pull Request no será aprobado para master. 🚀
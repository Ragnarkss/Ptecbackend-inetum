package karate.util;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;

import org.json.JSONObject;
import org.json.JSONArray;

class Reader {

    public static Properties loadProperties() {
        Properties props = new Properties();
        try {
            InputStream input = Uploader.class.getClassLoader().getResourceAsStream("config.properties");
            if (input == null) {
                throw new IllegalArgumentException("Property file not found in the classpath");
            }
            props.load(input);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return props;
    }
}

class Tools {

    public static String getDate(boolean Time) {
        DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyyyMMdd");
        DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("dd/MMM/yyyy HH:mm", Locale.ENGLISH);

        ZonedDateTime fechaActualTime = ZonedDateTime.now(ZoneId.of("America/Lima"));
        LocalDate fechaActual = LocalDate.now();
        return Time ? fechaActualTime.format(formatter2) : fechaActual.format(formatter1);
    }

    private static final Set<String> resultLogs = new LinkedHashSet<>();

    public static void log(String message) {
        System.out.println(message);
        resultLogs.add(message);

        Path resultDir = Paths.get("target", "karate-reports");
        Path filePath = resultDir.resolve("qmetry-import.md");

        try {
            Files.createDirectories(resultDir);
            Files.writeString(filePath, "## 🔄 INTEGRACIÓN QMETRY\n" 
                + String.join("\n", resultLogs), java.nio.file.StandardOpenOption.CREATE,
                    java.nio.file.StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            System.err.println("Error al escribir el archivo de logs: " + e.getMessage());
        }
    }
}

class Request {
    private String JIRA_URL = "https://innovacionpacifico.atlassian.net";
    private String QMETRY_URL = "https://qtmcloud.qmetry.com/rest/api";
    private String user_email = "";
    private String user_token = "";

    Request(String user_email, String user_token) {
        this.user_email = user_email;
        this.user_token = user_token;
    }

    private String authenticateBasic() {
        String userCredentials = user_email + ":" + user_token;
        String basicAuth = "Basic " + Base64.getEncoder().encodeToString(userCredentials.getBytes());
        return basicAuth;
    }

    public JSONObject getProfile() {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(JIRA_URL + "/rest/api/3/myself"))
                .header("Content-Type", "application/json")
                .header("Authorization", authenticateBasic())
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return new JSONObject(response.body());
            } else {
                return null;
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    public String validateCredential() {
        String formBody = "classifier=json&key=qtm4j-test-management&width=100%&height=100%";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        JIRA_URL + "/plugins/servlet/ac/com.infostretch.QmetryTestManager/qtm4j-test-management"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Authorization", authenticateBasic())
                .POST(HttpRequest.BodyPublishers.ofString(formBody))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JSONObject res = new JSONObject(response.body());
                return "jwt " + res.getString("contextJwt");
            } else {
                return null;
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    public String checkApiKey(String jwt, String projectId) {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(QMETRY_URL + "/ui/apikey/AUTOMATION/" + projectId))
                .header("Content-Type", "application/json")
                .header("Authorization", jwt)
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.body().equals("")) {
                return null;
            } else {
                JSONObject res = new JSONObject(response.body());
                return res.getString("key");
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    public String generateApiKey(String jwt, String projectId) {
        JSONObject body = new JSONObject();
        body.put("locale", "en_US");
        body.put("timezone", "America/Bogota");
        body.put("label", "Agent");
        body.put("apiKeyPurpose", "AUTOMATION");
        body.put("projectId", projectId);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(QMETRY_URL + "/ui/apikey/generate/"))
                .header("Content-Type", "application/json")
                .header("Authorization", jwt)
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 201) {
                JSONObject res = new JSONObject(response.body());
                return res.getString("key");
            } else {
                return null;
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    public JSONObject searchFolderCycle(String jwt, String projectId) {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(QMETRY_URL + "/ui/projects/" + projectId + "/testcycle-folders?withCount=true"))
                .header("Content-Type", "application/json")
                .header("Authorization", jwt)
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return new JSONObject(response.body());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    public JSONObject importResult(String apiKey, JSONObject body) {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(QMETRY_URL + "/automation/importresult"))
                .header("Content-Type", "application/json")
                .header("apiKey", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JSONObject res = new JSONObject(response.body());
            return res;
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    public HttpResponse<String> uploadResult(String apiKey, String url, String cucumberJson) {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "multipart/form-data")
                .header("apiKey", apiKey)
                .PUT(HttpRequest.BodyPublishers.ofString(cucumberJson))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response;
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    public JSONObject validateUpload(String apiKey, String trackingId) {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(QMETRY_URL + "/automation/importresult/track?trackingId=" + trackingId))
                .header("Content-Type", "application/json")
                .header("apiKey", apiKey)
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return new JSONObject(response.body());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    public JSONObject searchTask(String taskKey) {
        JSONObject body = new JSONObject();
        body.put("jql", "issuekey IN (" + taskKey + ")");

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(JIRA_URL + "/rest/api/3/search"))
                .header("Content-Type", "application/json")
                .header("Authorization", authenticateBasic())
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JSONObject res = new JSONObject(response.body());
            return res;
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    public JSONObject linkIssueCycle(String jwt, String cycleId, String issueId) {
        JSONObject body = new JSONObject();
        body.put("filter", new JSONObject().put("jql", "id IN (" + issueId + ")"));

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(QMETRY_URL + "/ui/testcycles/" + cycleId + "/requirements/link"))
                .header("Content-Type", "application/json")
                .header("Authorization", jwt)
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JSONObject res = new JSONObject(response.body());
            return res;
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }
}

class Data {

    public static JSONObject getImport(JSONObject props) {
        JSONObject fields = new JSONObject();
        fields.put("testCycle", testCycle(props));
        fields.put("testCase", testCase(props));
        fields.put("testCaseExecution", testCaseExecution(props));

        JSONObject body = new JSONObject();
        body.put("format", "cucumber");
        body.put("attachFile", true);
        body.put("isZip", false);
        body.put("environment", props.get("AMBIENTE"));
        body.put("matchTestSteps", true);
        body.put("fields", fields);
        return body;
    }

    private static JSONObject customFields(String name, String value) {
        JSONObject customField = new JSONObject();
        customField.put("name", name);
        customField.put("value", value);
        return customField;
    }

    private static JSONObject testCycle(JSONObject props) {
        JSONArray customFields = new JSONArray();
        customFields.put(Data.customFields("Plataforma", props.getString("PLATAFORMA")));
        customFields.put(Data.customFields("Quarter", props.getString("QUARTER")));
        customFields.put(Data.customFields("Sprint (Personalizado)", props.getString("SPRINT")));
        customFields.put(Data.customFields("Squad", props.getString("SQUAD")));

        JSONObject testCycle = new JSONObject();
        testCycle.put("description", "Automatizado con Karate DSL");
        testCycle.put("components", new JSONArray("[" + props.getString("COMPONENT") + "]"));
        testCycle.put("priority", props.getString("PRIORITY"));
        testCycle.put("status", "Done");
        testCycle.put("folderId", props.getString("FOLDER_ID"));
        testCycle.put("summary",
                props.getString("TASK") + "_" + props.getString("COMPONENT") + "_" + Tools.getDate(false));
        testCycle.put("assignee", props.getString("ACCOUNT_ID"));
        testCycle.put("reporter", props.getString("ACCOUNT_ID"));
        testCycle.put("plannedStartDate", Tools.getDate(true));
        testCycle.put("plannedEndDate", Tools.getDate(true));
        testCycle.put("customFields", customFields);
        return testCycle;
    }

    private static JSONObject testCase(JSONObject props) {
        JSONArray customFields = new JSONArray();
        customFields.put(new JSONObject()
                .put("name", "Automatizable")
                .put("value", props.getString("AUTOMATIZABLE"))
                .put("cascadeValue", props.getString("ESTADO")));
        customFields.put(customFields("Tipo de Prueba", props.getString("TIPO_PRUEBA")));

        JSONObject testCase = new JSONObject();
        testCase.put("description", "Automatizado con Karate DSL");
        testCase.put("components", new JSONArray("[" + props.getString("COMPONENT") + "]"));
        testCase.put("priority", props.getString("PRIORITY"));
        testCase.put("status", "Done");
        testCase.put("assignee", props.getString("ACCOUNT_ID"));
        testCase.put("reporter", props.getString("ACCOUNT_ID"));
        testCase.put("customFields", customFields);
        return testCase;
    }

    private static JSONObject testCaseExecution(JSONObject props) {
        JSONArray customFields = new JSONArray();
        customFields.put(customFields("Plataforma", (String) props.getString("PLATAFORMA")));

        JSONObject testCaseExecution = new JSONObject();
        testCaseExecution.put("comment", "Automatizado con Karate DSL");
        testCaseExecution.put("assignee", props.getString("ACCOUNT_ID"));
        testCaseExecution.put("customFields", customFields);
        return testCaseExecution;
    }
}

public class Uploader {

    private static Properties properties = Reader.loadProperties();
    private JSONObject props = new JSONObject();
    private Request request;

    public Uploader(String cucumberJson) {
        String userEmail = properties.getProperty("EMAIL", "");
        String userToken = properties.getProperty("APIKEY", "");
        String project = properties.getProperty("PROJECT_ID", "");
        String component = properties.getProperty("COMPONENT", "");
        String quarter = properties.getProperty("QUARTER", "Q1");
        String sprint = properties.getProperty("SPRINT", "Sprint 1");
        String squad = properties.getProperty("SQUAD", "");
        String ambiente = properties.getProperty("AMBIENTE", "Integration");
        String priority = properties.getProperty("PRIORITY", "Medium");
        String task = System.getProperty("karate.task") != null ? System.getProperty("karate.task") : "";

        if (!task.equals("")) {
            validateEnv("EMAIL", userEmail);
            validateEnv("APIKEY", userToken);
            validateEnv("PROJECT_ID", project);
            validateEnv("COMPONENT", component);
            validateEnv("SQUAD", squad);
            validateEnv("QUARTER", quarter);
            validateEnv("SPRINT", sprint);
            validateEnv("AMBIENTE", ambiente);
            validateEnv("PRIORITY", priority);

            props.put("ACCOUNT_ID", properties.getProperty("ACCOUNT_ID", ""));
            props.put("PROJECT_ID", project);

            // Test Case
            props.put("AUTOMATIZABLE", "Si");
            props.put("ESTADO", "Terminado");
            props.put("TIPO_PRUEBA", "Funcional");
            props.put("ENTORNO", "");

            // Test Cycle
            props.put("PLATAFORMA", "Back-End");
            props.put("COMPONENT", component);
            props.put("QUARTER", quarter);
            props.put("SPRINT", sprint);
            props.put("SQUAD", squad);
            props.put("AMBIENTE", ambiente);
            props.put("PRIORITY", priority);

            // Another
            props.put("CUCUMBER_JSON", cucumberJson);
            props.put("FOLDER_ID", "-1");
            props.put("TASK", task);

            this.request = new Request(userEmail, userToken);
            this.operation();
            System.out.println("===================================================================");
        }
    }

    private void validateEnv(String field, String value) {
        if (value.equals("")) {
            String errorMsg = String
                    .format("❌ [ERROR] No se ha configurado el campo %s en el archivo config.properties", field);
            Tools.log(errorMsg);
            throw new Error(errorMsg);
        }
    }

    private void operation() {
        // 0. Generar las credenciales
        String jwt = this.request.validateCredential();
        String error;
        if (jwt == null) {
            error = "[ERROR] No se pudo validar la credencial";
            Tools.log(error);
            throw new Error(error);
        }

        // 1. Obtener el perfil del usuario
        String accountId = props.getString("ACCOUNT_ID");
        if (accountId.equals("")) {
            JSONObject profile = this.request.getProfile();
            if (profile == null) {
                error = "[ERROR] No se pudo obtener el perfil del usuario";
                Tools.log(error);
                throw new Error(error);
            }
            props.put("ACCOUNT_ID", profile.getString("accountId"));
        }

        // 2. Obtener o generar el API Key
        String projectId = props.getString("PROJECT_ID");
        String apiKey = this.request.checkApiKey(jwt, projectId);
        if (apiKey == null)
            apiKey = this.request.generateApiKey(jwt, projectId);
        if (apiKey == null) {
            error = "[ERROR] No  se pudo generar la API Key";
            Tools.log(error);
            throw new Error(error);
        }

        // 3. Obtener el FolderID del ciclo de prueba según el squad
        JSONObject folderCycle = this.request.searchFolderCycle(jwt, projectId);
        JSONArray listFolder = folderCycle.getJSONArray("data");
        if (listFolder.length() == 0) {
            error = "[ERROR] No se pudo obtener la lista de carpetas";
            Tools.log(error);
            throw new Error(error);
        }

        String folderId = listFolder.toList().stream()
                .map(obj -> new JSONObject((HashMap<?, ?>) obj))
                .filter(folder -> folder.getString("name").equalsIgnoreCase(props.getString("SQUAD")))
                .findFirst()
                .map(folder -> String.valueOf(folder.getInt("id")))
                .orElse("-1");
        if (folderId.equals("-1")) {
            error = "[ERROR] No se encontró la carpeta del squad";
            Tools.log(error);
            throw new Error(error);
        }
        props.put("FOLDER_ID", folderId);

        // 4. Generar la solicitud de importación
        JSONObject ticket = this.request.importResult(apiKey, Data.getImport(props));
        String ticket_url = ticket.optString("url", null);
        if (ticket_url == null) {
            String message = ticket.getString("errorMessage");
            JSONArray errors = ticket.getJSONArray("errors");
            error = "[ERROR] " + message + "\n" + errors.toString(2);
            Tools.log(error);
            throw new Error(error);
        }
        Tools.log("🚀 Importación de resultados iniciada con ticket: " + ticket.getString("trackingId"));
        this.request.uploadResult(apiKey, ticket.getString("url"), props.getString("CUCUMBER_JSON"));

        // 5. Validar la importación
        String testCycleId = this.validateImport(apiKey, ticket.getString("trackingId"));
        if (testCycleId == "") {
            error = "[ERROR] No se pudo validar la importación";
            Tools.log(error);
            throw new Error(error);
        }

        // 6. Linkear la tarea con el ciclo de prueba
        JSONObject task = this.request.searchTask(props.getString("TASK"));
        JSONArray issues = task.has("issues") ? task.getJSONArray("issues") : new JSONArray();
        if (issues.length() > 0) {
            JSONObject issue = issues.getJSONObject(0);
            String issueId = issue.getString("id");
            this.request.linkIssueCycle(jwt, testCycleId, issueId);
            Tools.log("✅ Issue " + issue.getString("key") + " vinculada con ciclo de prueba " + testCycleId);
        } else {
            Tools.log("⚠️ No se encontró la tarea " + props.getString("TASK"));
        }
    }

    private String validateImport(String apiKey, String trackingId) {
        String response = "";
        int currentAttempts = 0;
        while (currentAttempts < 5) {
            try {
                JSONObject validate = this.request.validateUpload(apiKey, trackingId);
                String processStatus = validate.optString("processStatus", "");
                String importStatus = validate.optString("importStatus", "");
                if ("SUCCESS".equals(processStatus) || "SUCCESS".equals(importStatus)) {
                    Tools.log("✅ [SUCCESS] Importación exitosa (Intento" + (currentAttempts + 1) + ")");
                    JSONArray testCycle = validate.getJSONArray("summary");
                    response = testCycle.getJSONObject(0).getString("testCycleIssueKey");
                    break;
                } else if ("FAILED".equals(importStatus)) {
                    Tools.log("❌ [FAILED] Importación fallida (Intento" + (currentAttempts + 1) + ")");
                    Tools.log(validate.toString(2));
                    break;
                } else {
                    Tools.log("⏳ [PENDING] Importación en proceso (Intento" + (currentAttempts + 1) + ")");
                    currentAttempts++;
                    Thread.sleep(6000);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                Tools.log("❌ [FAILED] Error en la importación (Intento " + (currentAttempts + 1) + ")");
                Tools.log("Error: " + e.getMessage());
            }
        }
        return response;
    }
}
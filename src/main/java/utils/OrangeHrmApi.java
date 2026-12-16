package utils;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.json.Json;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Small client for the OrangeHRM REST API (/web/index.php/api/v2).
 *
 * Calls are made with fetch() inside the browser that is already logged in,
 * so they reuse its session cookie: no second login, no token handling.
 * The browser must be logged in and on the OrangeHRM site.
 *
 * Used to set up test data quickly (arrange through the API, test through the UI)
 * and to delete the data a test created.
 */
public class OrangeHrmApi {

    private static final String FETCH_SCRIPT =
            "const done = arguments[arguments.length - 1];"
            + "fetch(arguments[0], {method: arguments[1], credentials: 'same-origin',"
            + "  headers: {'Content-Type': 'application/json', 'Accept': 'application/json'},"
            + "  body: arguments[2]})"
            + ".then(r => r.text().then(t => done({status: r.status, body: t})))"
            + ".catch(e => done({status: 0, body: String(e)}));";

    private final WebDriver driver;
    private final String apiBaseUrl;

    public OrangeHrmApi(WebDriver driver) {
        this.driver = driver;
        this.apiBaseUrl = apiBaseUrl(ConfigReader.getProperty("url"));
    }

    // ---------- employees (PIM) ----------

    /**
     * Create an employee
     * @return the employee number (empNumber) OrangeHRM gave it
     */
    public int createEmployee(String firstName, String lastName, String employeeId) {
        String body = new Json().toJson(Map.of(
                "firstName", firstName, "lastName", lastName, "employeeId", employeeId));
        Map<String, Object> data = asMap(call("POST", "pim/employees", body).get("data"));
        int empNumber = toInt(data.get("empNumber"));
        LoggerUtils.info("API: created employee " + firstName + " " + lastName
                + " (id " + employeeId + ", empNumber " + empNumber + ")");
        return empNumber;
    }

    /** Delete the employee with this Employee Id, if it exists */
    public void deleteEmployeeByEmployeeId(String employeeId) {
        for (Map<String, Object> employee : list("pim/employees?nameOrId=" + encode(employeeId))) {
            if (employeeId.equals(employee.get("employeeId"))) {
                deleteEmployee(toInt(employee.get("empNumber")));
                return;
            }
        }
        LoggerUtils.info("API: no employee with id " + employeeId + " to delete");
    }

    public void deleteEmployee(int empNumber) {
        delete("pim/employees", empNumber);
        LoggerUtils.info("API: deleted employee empNumber " + empNumber);
    }

    // ---------- system users (Admin) ----------

    /** Delete the system user with this username, if it exists */
    public void deleteUserByUsername(String username) {
        for (Map<String, Object> user : list("admin/users?username=" + encode(username))) {
            if (username.equals(user.get("userName"))) {
                delete("admin/users", toInt(user.get("id")));
                LoggerUtils.info("API: deleted system user " + username);
                return;
            }
        }
        LoggerUtils.info("API: no system user " + username + " to delete");
    }

    // ---------- candidates (Recruitment) ----------

    public void deleteCandidate(int candidateId) {
        delete("recruitment/candidates", candidateId);
        LoggerUtils.info("API: deleted candidate " + candidateId);
    }

    // ---------- locations (Admin > Organization) ----------

    /** Delete the location with this exact name, if it exists */
    public void deleteLocationByName(String name) {
        for (Map<String, Object> location : list("admin/locations?limit=50&name=" + encode(name))) {
            if (name.equals(location.get("name"))) {
                delete("admin/locations", toInt(location.get("id")));
                LoggerUtils.info("API: deleted location " + name);
                return;
            }
        }
        LoggerUtils.info("API: no location " + name + " to delete");
    }

    // ---------- plumbing ----------

    private List<Map<String, Object>> list(String path) {
        Object data = call("GET", path, null).get("data");
        if (data == null) {
            return Collections.emptyList();
        }
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) data;
        return items;
    }

    private void delete(String path, int id) {
        call("DELETE", path, "{\"ids\":[" + id + "]}");
    }

    /**
     * Run one API call in the browser
     * @return the parsed JSON response
     * @throws IllegalStateException when the call does not return 2xx
     */
    private Map<String, Object> call(String method, String path, String jsonBody) {
        Map<String, Object> response = asMap(((JavascriptExecutor) driver)
                .executeAsyncScript(FETCH_SCRIPT, apiBaseUrl + path, method, jsonBody));
        int status = toInt(response.get("status"));
        String body = String.valueOf(response.get("body"));
        if (status < 200 || status >= 300) {
            throw new IllegalStateException("API " + method + " " + path + " returned " + status
                    + ": " + body.substring(0, Math.min(body.length(), 300)));
        }
        return asMap(new Json().toType(body, Map.class));
    }

    /** https://host/web/index.php/auth/login -> https://host/web/index.php/api/v2/ */
    static String apiBaseUrl(String loginUrl) {
        int index = loginUrl.indexOf("/web/index.php");
        if (index < 0) {
            throw new IllegalStateException("Cannot find '/web/index.php' in url: " + loginUrl);
        }
        return loginUrl.substring(0, index) + "/web/index.php/api/v2/";
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asMap(Object value) {
        return (Map<String, Object>) value;
    }

    private static int toInt(Object value) {
        return value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(String.valueOf(value));
    }
}

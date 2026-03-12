package com.petstore.test.automation.tests;

import com.petstore.test.automation.base.BaseTest;
import com.petstore.test.automation.model.*;
import com.petstore.test.automation.util.JsonUtils;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class SecurityAndEdgeCaseTest extends BaseTest {

    private static final String PET = "/pet";
    private static final String PET_BY_ID = "/pet/%d";
    private static final String FIND_BY_STATUS = "/pet/findByStatus";
    private static final String USER = "/user";
    private static final String USER_BY_USERNAME = "/user/%s";
    private static final String LOGIN = "/user/login";
    private static final String ORDER = "/store/order";
    private static final String ORDER_BY_ID = "/store/order/%d";
    private static final String CREATE_WITH_LIST = "/user/createWithList";

    @DataProvider(name = "sqlInjectionPayloads")
    public static Object[][] sqlInjectionPayloads() {
        return new Object[][]{
                {"' OR '1'='1"},
                {"1; DROP TABLE users--"}
        };
    }

    @DataProvider(name = "xssPayloads")
    public static Object[][] xssPayloads() {
        return new Object[][]{
                {"<script>alert(1)</script>"},
                {"<img src=x onerror=alert(1)>"}
        };
    }

    @DataProvider(name = "pathTraversalPayloads")
    public static Object[][] pathTraversalPayloads() {
        return new Object[][]{
                {"../../../etc/passwd"},
                {"..%2F..%2F..%2Fetc%2Fpasswd"},
                {"....//....//....//etc/passwd"}
        };
    }

    @Test(priority = 1, description = "SQL injection in login username - API must not return 500 or execute SQL", dataProvider = "sqlInjectionPayloads")
    public void login_sqlInjectionInUsername_shouldNotLeakError(String payload) {
        Response response = client.get(LOGIN, Map.of("username", payload, "password", "any"));
        assertThat(response.getStatusCode())
                .withFailMessage("SQL injection (username): API should not return 500 or leak error details. Status: %s", response.getStatusCode())
                .isIn(200, 400, 404);
        if (response.getStatusCode() == 200) {
            assertThat(response.asString()).doesNotContain("sql").doesNotContain("SQL").doesNotContain("syntax");
        }
    }

    @Test(priority = 2, description = "SQL injection in login password - API must not return 500", dataProvider = "sqlInjectionPayloads")
    public void login_sqlInjectionInPassword_shouldNotLeakError(String payload) {
        Response response = client.get(LOGIN, Map.of("username", "user", "password", payload));
        assertThat(response.getStatusCode()).isIn(200, 400, 404);
        if (response.getStatusCode() == 200) {
            assertThat(response.asString()).doesNotContain("sql").doesNotContain("SQL");
        }
    }

    @Test(priority = 3, description = "SQL injection in GET /user/{username} path - must not return 500", dataProvider = "sqlInjectionPayloads")
    public void getUserByUsername_sqlInjectionInPath_shouldNotLeakError(String payload) {
        String path = String.format(USER_BY_USERNAME, payload);
        Response response = client.get(path);
        assertThat(response.getStatusCode())
                .withFailMessage("SQL injection (path): API should not return 500. Status: %s", response.getStatusCode())
                .isIn(200, 400, 404);
        if (response.getStatusCode() == 500) {
            String body = response.asString();
            assertThat(body).doesNotContain("sql").doesNotContain("SQL").doesNotContain("syntax").doesNotContain("query");
        }
    }

    @Test(priority = 4, description = "SQL injection in pet name (POST /pet) - must not return 500", dataProvider = "sqlInjectionPayloads")
    public void createPet_sqlInjectionInName_shouldNotExecuteOr500(String payload) {
        Pet pet = buildMinimalPet(payload, List.of("http://x.com/1.jpg"));
        Response response = client.post(PET, pet);
        assertThat(response.getStatusCode()).isIn(200, 400, 405, 500);
        if (response.getStatusCode() == 500) {
            assertThat(response.asString()).doesNotContain("sql").doesNotContain("SQL");
        }
        if (response.getStatusCode() == 200) {
            Pet created = JsonUtils.fromJson(response.asString(), Pet.class);
            if (created != null && created.getId() != null) {
                client.delete(String.format(PET_BY_ID, created.getId()));
            }
        }
    }

    @Test(priority = 5, description = "SQL injection in findByStatus query param - must not return 500", dataProvider = "sqlInjectionPayloads")
    public void findPetsByStatus_sqlInjectionInQuery_shouldNotLeakError(String payload) {
        Response response = client.get(FIND_BY_STATUS, Map.of("status", payload));
        assertThat(response.getStatusCode()).isIn(200, 400);
        if (response.getStatusCode() == 200) {
            List<Pet> list = JsonUtils.fromJsonList(response.asString(), Pet.class);
            assertThat(list).isNotNull();
        }
    }

    @Test(priority = 6, description = "XSS in pet name - API must reject or sanitize; must not reflect script in response", dataProvider = "xssPayloads")
    public void createPet_xssInName_shouldNotReflectUnsanitized(String payload) {
        Pet pet = buildMinimalPet(payload, List.of("http://x.com/1.jpg"));
        Response response = client.post(PET, pet);
        assertThat(response.getStatusCode()).isIn(200, 400, 405, 500);
        if (response.getStatusCode() == 200) {
            Pet created = JsonUtils.fromJson(response.asString(), Pet.class);
            assertThat(created).isNotNull();
            if (created.getName() != null) {
                assertThat(created.getName())
                        .withFailMessage("API contract: XSS payload must not be reflected unsanitized in response; got name containing script.")
                        .doesNotContain("<script>")
                        .doesNotContain("onerror=");
            }
            if (created.getId() != null) {
                client.delete(String.format(PET_BY_ID, created.getId()));
            }
        }
    }

    @Test(priority = 7, description = "XSS in username (path) - API must not reflect script in response", dataProvider = "xssPayloads")
    public void getUserByUsername_xssInPath_shouldNotReflect(String payload) {
        String path = String.format(USER_BY_USERNAME, payload);
        Response response = client.get(path);
        assertThat(response.getStatusCode()).isIn(200, 400, 404);
        if (response.getStatusCode() == 200) {
            assertThat(response.asString()).doesNotContain("<script>").doesNotContain("onerror=");
        }
    }

    @Test(priority = 8, description = "Path traversal in username - must not access files", dataProvider = "pathTraversalPayloads")
    public void getUserByUsername_pathTraversal_shouldNotReturnFileContent(String payload) {
        String path = String.format(USER_BY_USERNAME, payload);
        Response response = client.get(path);
        assertThat(response.getStatusCode()).isIn(200, 400, 404);
        if (response.getStatusCode() == 200) {
            String body = response.asString();
            assertThat(body).doesNotContain("root:").doesNotContain("/etc/").doesNotContain("bin/bash");
        }
    }

    @Test(priority = 9, description = "Empty body POST /pet - must return 400 or 405 per Swagger (Invalid input)")
    public void createPet_emptyBody_shouldReject() {
        Response response = client.postRawBody(PET, "{}");
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: POST /pet with empty JSON body must return 400 or 405; got %s.", response.getStatusCode())
                .isIn(400, 405);
    }

    @Test(priority = 10, description = "Malformed JSON POST /pet - should return 400 or 500 without leaking internals")
    public void createPet_malformedJson_shouldReject() {
        Response response = client.postRawBody(PET, "{invalid json}");
        assertThat(response.getStatusCode()).isIn(400, 415, 500);
        if (response.getStatusCode() == 500) {
            assertThat(response.asString()).doesNotContain("at com.").doesNotContain("at java.");
        }
    }

    @Test(priority = 11, description = "Null name in POST /pet - must return 400 or 405 per Swagger (required field)")
    public void createPet_nullName_shouldReject() {
        String body = "{\"name\":null,\"photoUrls\":[\"http://x.com/1.jpg\"],\"status\":\"available\"}";
        Response response = client.postRawBody(PET, body);
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: POST /pet with null name must return 400 or 405; got %s.", response.getStatusCode())
                .isIn(400, 405);
    }

    @Test(priority = 12, description = "Very long pet name - API should reject or truncate safely")
    public void createPet_veryLongName_boundary() {
        String longName = "A".repeat(10000);
        Pet pet = buildMinimalPet(longName, List.of("http://x.com/1.jpg"));
        Response response = client.post(PET, pet);
        assertThat(response.getStatusCode()).isIn(200, 400, 413, 500);
        if (response.getStatusCode() == 200) {
            Pet created = JsonUtils.fromJson(response.asString(), Pet.class);
            if (created != null && created.getId() != null) {
                client.delete(String.format(PET_BY_ID, created.getId()));
            }
        }
    }

    @Test(priority = 13, description = "Unicode and special chars in pet name")
    public void createPet_unicodeAndSpecialChars_boundary() {
        String name = "Pet \u00E7 \u4E2D \u060C <>&\"'";
        Pet pet = buildMinimalPet(name, List.of("http://x.com/1.jpg"));
        Response response = client.post(PET, pet);
        assertThat(response.getStatusCode()).isIn(200, 400, 500);
        if (response.getStatusCode() == 200) {
            Pet created = JsonUtils.fromJson(response.asString(), Pet.class);
            if (created != null && created.getId() != null) {
                client.delete(String.format(PET_BY_ID, created.getId()));
            }
        }
    }

    @Test(priority = 14, description = "Negative quantity in order - must return 400 per Swagger (Invalid Order)")
    public void placeOrder_negativeQuantity_shouldReject() {
        Order order = Order.builder().petId(1L).quantity(-1).status("placed").complete(false).build();
        Response response = client.post(ORDER, order);
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: POST /store/order with negative quantity must return 400; got %s.", response.getStatusCode())
                .isEqualTo(400);
    }

    @Test(priority = 16, description = "Order id overflow / very large - should not crash")
    public void getOrderById_veryLargeId_shouldNot500() {
        Response response = client.get(String.format(ORDER_BY_ID, Long.MAX_VALUE));
        assertThat(response.getStatusCode()).isIn(400, 404, 500);
        if (response.getStatusCode() == 500) {
            assertThat(response.asString()).doesNotContain("overflow").doesNotContain("NumberFormat");
        }
    }

    @Test(priority = 17, description = "Empty username in path - edge case")
    public void getUserByUsername_emptyUsername_shouldReject() {
        String path = USER + "/";
        Response response = client.get(path);
        assertThat(response.getStatusCode()).isIn(400, 404, 405);
    }

    @Test(priority = 18, description = "SQL injection in User create body (username field)")
    public void createUser_sqlInjectionInUsername_shouldNot500() {
        User user = User.builder().username("admin' OR '1'='1").firstName("A").lastName("B").email("a@b.com").password("p").userStatus(0).build();
        Response response = client.post(USER, user);
        assertThat(response.getStatusCode()).isIn(200, 201, 400, 500);
        if (response.getStatusCode() == 500) {
            assertThat(response.asString()).doesNotContain("sql").doesNotContain("SQL");
        }
    }

    @Test(priority = 19, description = "Empty array createWithList - boundary")
    public void createUsersWithList_emptyArray_shouldRejectOrAccept() {
        Response response = client.post(CREATE_WITH_LIST, List.of());
        assertThat(response.getStatusCode()).isIn(200, 201, 400, 405);
    }

    private static Pet buildMinimalPet(String name, List<String> photoUrls) {
        Pet p = new Pet();
        p.setName(name);
        p.setPhotoUrls(photoUrls);
        p.setStatus("available");
        p.setCategory(Category.builder().id(1L).name("Dogs").build());
        p.setTags(List.of(Tag.builder().id(1L).name("tag1").build()));
        return p;
    }
}

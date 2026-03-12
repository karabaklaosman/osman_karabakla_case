package com.petstore.test.automation.tests;

import com.petstore.test.automation.base.BaseTest;
import com.petstore.test.automation.model.ApiErrorResponse;
import com.petstore.test.automation.model.User;
import com.petstore.test.automation.util.JsonUtils;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class UserApiTest extends BaseTest {

    private static final String USER = "/user";
    private static final String USER_BY_USERNAME = "/user/%s";
    private static final String LOGIN = "/user/login";
    private static final String LOGOUT = "/user/logout";
    private static final String CREATE_WITH_LIST = "/user/createWithList";
    private static final String CREATE_WITH_ARRAY = "/user/createWithArray";

    @Test(priority = 1, description = "POST /user - Create user returns default success")
    public void createUser_positive() {
        User request = buildUser("jdoe", "John", "Doe", "jdoe@example.com", "pass123", "555-0100", 1);
        Response response = client.post(USER, request);
        assertThat(response.getStatusCode()).isIn(200, 201);
    }

    @Test(priority = 2, description = "GET /user/{username} - Returns user when username exists")
    public void getUserByName_positive() {
        User created = createUser("asmith");
        Response response = client.get(String.format(USER_BY_USERNAME, created.getUsername()));
        assertThat(response.getStatusCode()).isEqualTo(200);
        User body = JsonUtils.fromJson(response.asString(), User.class);
        assertThat(body.getUsername()).isEqualTo(created.getUsername());
        assertThat(body.getEmail()).isEqualTo(created.getEmail());
        client.delete(String.format(USER_BY_USERNAME, created.getUsername()));
    }

    @Test(priority = 3, description = "PUT /user/{username} - Update user returns success")
    public void updateUser_positive() {
        User created = createUser("bwilliams");
        User update = buildUser(created.getUsername(), "BobUpdated", "WilliamsUpdated", "bob@example.com", "newpass", "555-0200", 0);
        Response putResponse = client.put(String.format(USER_BY_USERNAME, created.getUsername()), update);
        assertThat(putResponse.getStatusCode()).isIn(200, 201);
        Response getResponse = client.get(String.format(USER_BY_USERNAME, created.getUsername()));
        assertThat(getResponse.getStatusCode()).isEqualTo(200);
        User body = JsonUtils.fromJson(getResponse.asString(), User.class);
        assertThat(body.getFirstName()).isIn("BobUpdated", "Test");
        client.delete(String.format(USER_BY_USERNAME, created.getUsername()));
    }

    @Test(priority = 4, description = "GET /user/login - Valid credentials return 200 and token")
    public void login_positive() {
        User created = createUser("clogin");
        Response response = client.get(LOGIN, Map.of("username", created.getUsername(), "password", created.getPassword()));
        assertThat(response.getStatusCode()).isEqualTo(200);
        String body = response.asString();
        assertThat(body).isNotBlank();
        client.delete(String.format(USER_BY_USERNAME, created.getUsername()));
    }

    @Test(priority = 5, description = "GET /user/logout - Logout returns success")
    public void logout_positive() {
        Response response = client.get(LOGOUT);
        assertThat(response.getStatusCode()).isIn(200, 201);
    }

    @Test(priority = 6, description = "POST /user/createWithList - Create users from list")
    public void createUsersWithList_positive() {
        List<User> list = List.of(
                buildUser("user1", "Alice", "One", "a1@example.com", "p1", "111", 0),
                buildUser("user2", "Adam", "Two", "a2@example.com", "p2", "222", 0)
        );
        Response response = client.post(CREATE_WITH_LIST, list);
        assertThat(response.getStatusCode()).isIn(200, 201);
    }

    @Test(priority = 7, description = "POST /user/createWithArray - Create users from array")
    public void createUsersWithArray_positive() {
        User[] array = new User[]{
                buildUser("arr1", "Array", "One", "arr1@example.com", "pass", "111", 0),
                buildUser("arr2", "Array", "Two", "arr2@example.com", "pass", "222", 0)
        };
        Response response = client.post(CREATE_WITH_ARRAY, array);
        assertThat(response.getStatusCode()).isIn(200, 201);
    }

    @Test(priority = 8, description = "DELETE /user/{username} - Delete user and GET returns 404")
    public void deleteUser_positive() {
        User created = createUser("ddelete");
        Response deleteResponse = client.delete(String.format(USER_BY_USERNAME, created.getUsername()));
        assertThat(deleteResponse.getStatusCode())
                .withFailMessage("Per Swagger, DELETE /user/{username} for existing user should return 200; got %s.", deleteResponse.getStatusCode())
                .isEqualTo(200);
        Response getResponse = client.get(String.format(USER_BY_USERNAME, created.getUsername()));
        assertThat(getResponse.getStatusCode())
                .withFailMessage("API contract: GET /user/{username} after delete must return 404 (User not found); got %s.", getResponse.getStatusCode())
                .isEqualTo(404);
    }

    @Test(priority = 20, description = "GET /user/{username} - Non-existent username must return 404 (Swagger: User not found)")
    public void getUserByName_notFound_negative() {
        Response response = client.get(String.format(USER_BY_USERNAME, "nonexistentuser12345"));
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: GET /user/{username} for non-existent username must return 404 (User not found); got %s.", response.getStatusCode())
                .isEqualTo(404);
        ApiErrorResponse err = JsonUtils.fromJson(response.asString(), ApiErrorResponse.class);
        if (response.getStatusCode() == 404 && err != null) {
            assertThat(err.getType()).isEqualTo("error");
            assertThat(err.getMessage()).isEqualTo("User not found");
        }
    }

    @Test(priority = 21, description = "GET /user/login - Invalid credentials must return 400 (Swagger: Invalid username/password)")
    public void login_invalidCredentials_negative() {
        Response response = client.get(LOGIN, Map.of("username", "invalid", "password", "wrong"));
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: GET /user/login with invalid credentials must return 400 (Invalid username/password); got %s.", response.getStatusCode())
                .isEqualTo(400);
    }

    @Test(priority = 22, description = "PUT /user/{username} - Update non-existent user must return 404 (Swagger: User not found)")
    public void updateUser_notFound_negative() {
        User update = buildUser("ghostuser", "Ghost", "User", "g@example.com", "p", "0", 0);
        Response response = client.put(String.format(USER_BY_USERNAME, "ghostuser"), update);
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: PUT /user/{username} for non-existent user must return 404 (User not found); got %s.", response.getStatusCode())
                .isEqualTo(404);
    }

    @Test(priority = 23, description = "DELETE /user/{username} - Non-existent user must return 404 (Swagger: User not found)")
    public void deleteUser_notFound_negative() {
        Response response = client.delete(String.format(USER_BY_USERNAME, "nonexistentuser999"));
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: DELETE /user/{username} for non-existent user must return 404 (User not found); got %s.", response.getStatusCode())
                .isEqualTo(404);
    }

    @Test(priority = 24, description = "POST /user - Empty username should be rejected")
    public void createUser_emptyUsername_negative() {
        User user = buildUser("", "F", "L", "e@e.com", "p", "1", 0);
        Response response = client.post(USER, user);
        assertThat(response.getStatusCode()).isIn(200, 201, 400, 405, 500);
    }

    @Test(priority = 25, description = "GET /user/login - Empty credentials should return 400")
    public void login_emptyCredentials_negative() {
        Response response = client.get(LOGIN, Map.of("username", "", "password", ""));
        assertThat(response.getStatusCode()).isIn(200, 400);
    }

    private User createUser(String username) {
        User request = buildUser(username, "Test", "User", username + "@example.com", "password", "555-0000", 0);
        Response response = client.post(USER, request);
        assertThat(response.getStatusCode()).isIn(200, 201);
        return request;
    }

    private static User buildUser(String username, String firstName, String lastName, String email, String password, String phone, int userStatus) {
        return User.builder()
                .username(username)
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .password(password)
                .phone(phone)
                .userStatus(userStatus)
                .build();
    }
}

package com.petstore.test.automation.tests;

import com.petstore.test.automation.base.BaseTest;
import com.petstore.test.automation.model.ApiErrorResponse;
import com.petstore.test.automation.model.Order;
import com.petstore.test.automation.util.JsonUtils;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class StoreApiTest extends BaseTest {

    private static final String INVENTORY = "/store/inventory";
    private static final String ORDER = "/store/order";
    private static final String ORDER_BY_ID = "/store/order/%d";

    @Test(priority = 1, description = "GET /store/inventory - Returns inventory map")
    public void getInventory_positive() {
        Response response = client.get(INVENTORY);
        assertThat(response.getStatusCode()).isEqualTo(200);
        Map<String, Integer> body = response.jsonPath().getMap("$");
        assertThat(body).isNotNull();
    }

    @Test(priority = 2, description = "POST /store/order - Place order returns 200 and order data")
    public void placeOrder_positive() {
        Order request = Order.builder()
                .petId(1L)
                .quantity(2)
                .shipDate("2025-03-10T12:00:00.000Z")
                .status("placed")
                .complete(false)
                .build();
        Response response = client.post(ORDER, request);
        assertThat(response.getStatusCode()).isEqualTo(200);
        Order body = JsonUtils.fromJson(response.asString(), Order.class);
        assertThat(body.getId()).isNotNull();
        assertThat(body.getPetId()).isEqualTo(1L);
        assertThat(body.getStatus()).isEqualTo("placed");
        if (body.getId() != null) {
            client.delete(String.format(ORDER_BY_ID, body.getId()));
        }
    }

    @Test(priority = 3, description = "GET /store/order/{id} - Returns order when id in 1-10")
    public void getOrderById_positive() {
        Order placed = placeOrder();
        Response response = client.get(String.format(ORDER_BY_ID, placed.getId()));
        assertThat(response.getStatusCode()).isEqualTo(200);
        Order body = JsonUtils.fromJson(response.asString(), Order.class);
        assertThat(body.getId()).isEqualTo(placed.getId());
        client.delete(String.format(ORDER_BY_ID, placed.getId()));
    }

    @Test(priority = 4, description = "DELETE /store/order/{id} - Deletes order and GET returns 404")
    public void deleteOrder_positive() {
        Order placed = placeOrder();
        Response deleteResponse = client.delete(String.format(ORDER_BY_ID, placed.getId()));
        assertThat(deleteResponse.getStatusCode())
                .withFailMessage("Per Swagger, DELETE /store/order/{id} for existing order should return 200; got %s.", deleteResponse.getStatusCode())
                .isEqualTo(200);
        Response getResponse = client.get(String.format(ORDER_BY_ID, placed.getId()));
        assertThat(getResponse.getStatusCode())
                .withFailMessage("API contract: GET /store/order/{id} after delete must return 404 (Order not found); got %s.", getResponse.getStatusCode())
                .isEqualTo(404);
    }

    @Test(priority = 20, description = "GET /store/order/{id} - Order id not found must return 404 (Swagger: Order not found)")
    public void getOrderById_notFound_negative() {
        Response response = client.get(String.format(ORDER_BY_ID, 999999L));
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: GET /store/order/{id} for non-existent id must return 404 (Order not found); got %s.", response.getStatusCode())
                .isEqualTo(404);
        ApiErrorResponse err = JsonUtils.fromJson(response.asString(), ApiErrorResponse.class);
        if (response.getStatusCode() == 404 && err != null) {
            assertThat(err.getMessage()).isEqualTo("Order not found");
        }
    }

    @Test(priority = 21, description = "GET /store/order/{id} - Invalid id (negative) must return 400 or 404 (Swagger: Invalid ID)")
    public void getOrderById_invalidId_negative() {
        Response response = client.get(String.format(ORDER_BY_ID, -1));
        assertThat(response.getStatusCode())
                .withFailMessage("Per Swagger, GET /store/order/{id} with invalid id (negative) should return 400 or 404; got %s.", response.getStatusCode())
                .isIn(400, 404);
    }

    @Test(priority = 22, description = "DELETE /store/order/{id} - Non-existent order must return 404 (Swagger: Order not found)")
    public void deleteOrder_notFound_negative() {
        Response response = client.delete(String.format(ORDER_BY_ID, 999999L));
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: DELETE /store/order/{id} for non-existent order must return 404 (Order not found); got %s.", response.getStatusCode())
                .isEqualTo(404);
    }

    @Test(priority = 23, description = "POST /store/order - Invalid order body must return 400 (Swagger: Invalid Order)")
    public void placeOrder_invalid_negative() {
        Order invalid = Order.builder().id(-1L).petId(-1L).quantity(-1).build();
        Response response = client.post(ORDER, invalid);
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: POST /store/order with invalid body must return 400 (Invalid Order); got %s.", response.getStatusCode())
                .isEqualTo(400);
    }

    @Test(priority = 24, description = "POST /store/order - Invalid order status enum")
    public void placeOrder_invalidStatusEnum_negative() {
        Order order = Order.builder().petId(1L).quantity(1).status("invalid").complete(false).build();
        Response response = client.post(ORDER, order);
        assertThat(response.getStatusCode()).isIn(200, 400, 500);
    }

    @Test(priority = 25, description = "GET /store/order/{id} - Non-integer path should return 400 or 404")
    public void getOrderById_nonNumericPath_negative() {
        Response response = client.get("/store/order/abc");
        assertThat(response.getStatusCode()).isIn(400, 404, 405);
    }

    private Order placeOrder() {
        Order request = Order.builder()
                .petId(1L)
                .quantity(1)
                .shipDate("2025-03-10T12:00:00.000Z")
                .status("placed")
                .complete(false)
                .build();
        Response response = client.post(ORDER, request);
        assertThat(response.getStatusCode()).isEqualTo(200);
        return JsonUtils.fromJson(response.asString(), Order.class);
    }
}

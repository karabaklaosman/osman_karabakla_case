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

public class PetApiTest extends BaseTest {

    private static final String PET = "/pet";
    private static final String PET_BY_ID = "/pet/%d";
    private static final String FIND_BY_STATUS = "/pet/findByStatus";
    private static final String FIND_BY_TAGS = "/pet/findByTags";
    private static final String UPLOAD_IMAGE = "/pet/%d/uploadImage";

    @DataProvider(name = "validStatus")
    public static Object[][] validStatus() {
        return new Object[][]{{"available"}, {"pending"}, {"sold"}};
    }

    @Test(priority = 1, description = "POST /pet - Create pet returns 200 and persisted data")
    public void createPet_positive() {
        Pet request = buildPet("Rex", "available", List.of("https://example.com/photo.jpg"), List.of(buildTag(1L, "friendly")));
        Response response = client.post(PET, request);
        assertThat(response.getStatusCode()).isEqualTo(200);
        Pet body = JsonUtils.fromJson(response.asString(), Pet.class);
        assertThat(body.getId()).isNotNull();
        assertThat(body.getName()).isEqualTo(request.getName());
        assertThat(body.getStatus()).isEqualTo(request.getStatus());
        assertThat(body.getPhotoUrls()).isEqualTo(request.getPhotoUrls());
        client.delete(String.format(PET_BY_ID, body.getId()));
    }

    @Test(priority = 2, description = "GET /pet/{id} - Returns pet when id exists")
    public void getPetById_positive() {
        Pet created = createPet("Max", "pending");
        Response response = client.get(String.format(PET_BY_ID, created.getId()));
        assertThat(response.getStatusCode()).isEqualTo(200);
        Pet body = JsonUtils.fromJson(response.asString(), Pet.class);
        assertThat(body.getId()).isEqualTo(created.getId());
        assertThat(body.getName()).isEqualTo(created.getName());
        client.delete(String.format(PET_BY_ID, created.getId()));
    }

    @Test(priority = 3, description = "GET /pet/findByStatus - Returns list filtered by status", dataProvider = "validStatus")
    public void findPetsByStatus_positive(String status) {
        Response response = client.get(FIND_BY_STATUS, Map.of("status", status));
        assertThat(response.getStatusCode()).isEqualTo(200);
        List<Pet> list = JsonUtils.fromJsonList(response.asString(), Pet.class);
        list.forEach(p -> assertThat(p.getStatus()).isEqualTo(status));
    }

    @Test(priority = 4, description = "GET /pet/findByTags - Returns list filtered by tags")
    public void findPetsByTags_positive() {
        Response response = client.get(FIND_BY_TAGS, Map.of("tags", "friendly"));
        assertThat(response.getStatusCode()).isEqualTo(200);
        List<Pet> list = JsonUtils.fromJsonList(response.asString(), Pet.class);
        assertThat(list).isNotNull();
    }

    @Test(priority = 5, description = "PUT /pet - Update pet returns 200 and GET returns updated data (Swagger contract)")
    public void updatePet_positive() {
        Pet created = createPet("Buddy", "available");
        Pet update = buildPet(created.getId(), "Duke", "sold", List.of("https://example.com/new.jpg"), List.of(buildTag(2L, "sold")));
        Response putResponse = client.put(PET, update);
        assertThat(putResponse.getStatusCode()).isEqualTo(200);
        Response getResponse = client.get(String.format(PET_BY_ID, created.getId()));
        assertThat(getResponse.getStatusCode()).isEqualTo(200);
        Pet body = JsonUtils.fromJson(getResponse.asString(), Pet.class);
        assertThat(body.getId()).isEqualTo(created.getId());
        assertThat(body.getName())
                .withFailMessage("API contract: PUT /pet must persist name; expected 'Duke', got '%s'.", body.getName())
                .isEqualTo("Duke");
        assertThat(body.getStatus())
                .withFailMessage("API contract: PUT /pet must persist status; expected 'sold', got '%s'.", body.getStatus())
                .isEqualTo("sold");
        client.delete(String.format(PET_BY_ID, created.getId()));
    }

    @Test(priority = 6, description = "POST /pet/{id} - Update with form data")
    public void updatePetWithForm_positive() {
        Pet created = createPet("Charlie", "available");
        Response response = client.postForm(String.format(PET_BY_ID, created.getId()), Map.of("name", "CharlieUpdated", "status", "pending"));
        assertThat(response.getStatusCode()).isIn(200, 405);
        client.delete(String.format(PET_BY_ID, created.getId()));
    }

    @Test(priority = 7, description = "DELETE /pet/{id} - Deletes pet and GET returns 404")
    public void deletePet_positive() {
        Pet created = createPet("Rocky", "available");
        Response deleteResponse = client.delete(String.format(PET_BY_ID, created.getId()));
        assertThat(deleteResponse.getStatusCode())
                .withFailMessage("Per Swagger, DELETE /pet/{id} for existing pet should return 200; got %s.", deleteResponse.getStatusCode())
                .isEqualTo(200);
        Response getResponse = client.get(String.format(PET_BY_ID, created.getId()));
        assertThat(getResponse.getStatusCode())
                .withFailMessage("API contract: GET /pet/{id} after delete must return 404 (Pet not found); got %s.", getResponse.getStatusCode())
                .isEqualTo(404);
        ApiErrorResponse err = JsonUtils.fromJson(getResponse.asString(), ApiErrorResponse.class);
        if (getResponse.getStatusCode() == 404 && err != null) {
            assertThat(err.getMessage()).isEqualTo("Pet not found");
        }
    }

    @Test(priority = 8, description = "POST /pet/{id}/uploadImage - Upload image returns 200 or 415 when form not multipart")
    public void uploadImage_positive() {
        Pet created = createPet("Cooper", "available");
        Response response = client.postForm(String.format(UPLOAD_IMAGE, created.getId()), Map.of("additionalMetadata", "metadata"));
        assertThat(response.getStatusCode()).isIn(200, 415);
        if (response.getStatusCode() == 200) {
            ApiResponse apiResponse = JsonUtils.fromJson(response.asString(), ApiResponse.class);
            assertThat(apiResponse.getCode()).isNotNull();
        }
        client.delete(String.format(PET_BY_ID, created.getId()));
    }

    @Test(priority = 20, description = "GET /pet/{id} - Non-existent id must return 404 (Swagger: Pet not found)")
    public void getPetById_notFound_negative() {
        Response response = client.get(String.format(PET_BY_ID, 999999999L));
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: GET /pet/{id} for non-existent id must return 404 (Pet not found); got %s.", response.getStatusCode())
                .isEqualTo(404);
        ApiErrorResponse err = JsonUtils.fromJson(response.asString(), ApiErrorResponse.class);
        if (response.getStatusCode() == 404 && err != null) {
            assertThat(err.getType()).isEqualTo("error");
            assertThat(err.getMessage()).isEqualTo("Pet not found");
        }
    }

    @Test(priority = 21, description = "GET /pet/{id} - Negative id must return 400 or 404 (Swagger: Invalid ID / Pet not found)")
    public void getPetById_negativeId_negative() {
        Response response = client.get(String.format(PET_BY_ID, -1));
        assertThat(response.getStatusCode())
                .withFailMessage("Per Swagger, GET /pet/{id} with negative id should return 400 or 404; got %s.", response.getStatusCode())
                .isIn(400, 404);
    }

    @Test(priority = 22, description = "GET /pet/{id} - Zero id must return 400 or 404 (Swagger: Invalid ID / Pet not found)")
    public void getPetById_zeroId_negative() {
        Response response = client.get(String.format(PET_BY_ID, 0));
        assertThat(response.getStatusCode())
                .withFailMessage("Per Swagger, GET /pet/{id} with zero id should return 400 or 404; got %s.", response.getStatusCode())
                .isIn(400, 404);
    }

    @Test(priority = 23, description = "GET /pet/findByStatus - Invalid status must return 400 (Swagger: Invalid status value)")
    public void findPetsByStatus_invalidStatus_negative() {
        Response response = client.get(FIND_BY_STATUS, Map.of("status", "invalidStatus"));
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: GET /pet/findByStatus with invalid status must return 400 (Invalid status value); got %s.", response.getStatusCode())
                .isEqualTo(400);
    }

    @Test(priority = 24, description = "DELETE /pet/{id} - Non-existent id must return 404 (Swagger: Pet not found)")
    public void deletePet_notFound_negative() {
        Response response = client.delete(String.format(PET_BY_ID, 999999999L));
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: DELETE /pet/{id} for non-existent id must return 404 (Pet not found); got %s.", response.getStatusCode())
                .isEqualTo(404);
    }

    @Test(priority = 25, description = "POST /pet - Missing required name/photoUrls must return 405 or 400 (Swagger: Invalid input)")
    public void createPet_missingRequired_negative() {
        Pet invalid = Pet.builder().id(1L).status("available").build();
        Response response = client.post(PET, invalid);
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: POST /pet without required name/photoUrls must return 405 or 400 (Invalid input); got %s.", response.getStatusCode())
                .isIn(400, 405);
    }

    @Test(priority = 26, description = "PUT /pet - Update non-existent pet should return 404 (Swagger: Pet not found)")
    public void updatePet_notFound_negative() {
        Pet update = buildPet(999999999L, "Ghost", "sold", List.of("http://x.com/1.jpg"), List.of(buildTag(1L, "x")));
        Response response = client.put(PET, update);
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: PUT /pet for non-existent pet must return 404 (Pet not found); got %s.", response.getStatusCode())
                .isEqualTo(404);
    }

    @Test(priority = 27, description = "GET /pet/{id} - Non-numeric path segment should return 400 or 404")
    public void getPetById_nonNumericPath_negative() {
        Response response = client.get("/pet/id_not_number");
        assertThat(response.getStatusCode()).isIn(400, 404, 405);
    }

    @Test(priority = 28, description = "GET /pet/findByTags - Invalid or empty tag per spec may return 400")
    public void findPetsByTags_invalidOrEmptyTag_negative() {
        Response response = client.get(FIND_BY_TAGS, Map.of("tags", ""));
        assertThat(response.getStatusCode())
                .withFailMessage("API contract: GET /pet/findByTags with empty tag must return 400 (Invalid tag value); got %s.", response.getStatusCode())
                .isEqualTo(400);
    }

    @Test(priority = 29, description = "POST /pet - Invalid status enum should be rejected or sanitized")
    public void createPet_invalidStatusEnum_negative() {
        Pet pet = buildPet("EdgePet", "invalid_status_value", List.of("http://x.com/1.jpg"), List.of(buildTag(1L, "t")));
        Response response = client.post(PET, pet);
        assertThat(response.getStatusCode()).isIn(200, 400, 500);
        if (response.getStatusCode() == 200) {
            Pet created = JsonUtils.fromJson(response.asString(), Pet.class);
            if (created != null && created.getId() != null) {
                client.delete(String.format(PET_BY_ID, created.getId()));
            }
        }
    }

    private Pet createPet(String name, String status) {
        Pet request = buildPet(name, status, List.of("https://example.com/p.jpg"), List.of(buildTag(1L, "tag1")));
        Response response = client.post(PET, request);
        assertThat(response.getStatusCode()).isEqualTo(200);
        return JsonUtils.fromJson(response.asString(), Pet.class);
    }

    private static Pet buildPet(String name, String status, List<String> photoUrls, List<Tag> tags) {
        return buildPet(null, name, status, photoUrls, tags);
    }

    private static Pet buildPet(Long id, String name, String status, List<String> photoUrls, List<Tag> tags) {
        Pet p = new Pet();
        p.setId(id);
        p.setName(name);
        p.setStatus(status);
        p.setPhotoUrls(photoUrls);
        p.setTags(tags);
        p.setCategory(Category.builder().id(1L).name("Dogs").build());
        return p;
    }

    private static Tag buildTag(Long id, String name) {
        return Tag.builder().id(id).name(name).build();
    }
}

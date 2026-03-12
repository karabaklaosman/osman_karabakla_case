package com.petstore.test.automation.client;

import io.restassured.internal.RestAssuredResponseImpl;
import io.restassured.internal.ResponseParserRegistrar;
import io.restassured.internal.http.HttpResponseException;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public final class PetStoreClient {

    private final RequestSpecification spec;

    public PetStoreClient(RequestSpecification spec) {
        this.spec = spec;
    }

    private static Response fromException(HttpResponseException e) {
        RestAssuredResponseImpl resp = new RestAssuredResponseImpl();
        resp.parseResponse(e.getResponse(), null, false, new ResponseParserRegistrar());
        return resp;
    }

    public Response get(String path) {
        return get(path, null);
    }

    public Response get(String path, Map<String, Object> queryParams) {
        try {
            var req = given().spec(spec).when();
            if (queryParams != null && !queryParams.isEmpty()) {
                req.queryParams(queryParams);
            }
            return req.get(path);
        } catch (Exception e) {
            if (e instanceof HttpResponseException) {
                return fromException((HttpResponseException) e);
            }
            throw e instanceof RuntimeException ? (RuntimeException) e : new RuntimeException(e);
        }
    }

    public Response post(String path, Object body) {
        try {
            return given().spec(spec).body(body).when().post(path);
        } catch (Exception e) {
            if (e instanceof HttpResponseException) {
                return fromException((HttpResponseException) e);
            }
            throw e instanceof RuntimeException ? (RuntimeException) e : new RuntimeException(e);
        }
    }

    public Response put(String path, Object body) {
        try {
            return given().spec(spec).body(body).when().put(path);
        } catch (Exception e) {
            if (e instanceof HttpResponseException) {
                return fromException((HttpResponseException) e);
            }
            throw e instanceof RuntimeException ? (RuntimeException) e : new RuntimeException(e);
        }
    }

    public Response delete(String path) {
        try {
            return given().spec(spec).when().delete(path);
        } catch (Exception e) {
            if (e instanceof HttpResponseException) {
                return fromException((HttpResponseException) e);
            }
            throw e instanceof RuntimeException ? (RuntimeException) e : new RuntimeException(e);
        }
    }

    public Response postForm(String path, Map<String, Object> formParams) {
        try {
            return given().spec(spec).contentType("application/x-www-form-urlencoded").formParams(formParams).when().post(path);
        } catch (Exception e) {
            if (e instanceof HttpResponseException) {
                return fromException((HttpResponseException) e);
            }
            throw e instanceof RuntimeException ? (RuntimeException) e : new RuntimeException(e);
        }
    }

    public Response postMultipart(String path, String controlName, Object fileOrValue) {
        try {
            return given().spec(spec).multiPart(controlName, fileOrValue).when().post(path);
        } catch (Exception e) {
            if (e instanceof HttpResponseException) {
                return fromException((HttpResponseException) e);
            }
            throw e instanceof RuntimeException ? (RuntimeException) e : new RuntimeException(e);
        }
    }

    public Response postRawBody(String path, String rawBody) {
        try {
            return given().spec(spec).contentType("application/json").body(rawBody).when().post(path);
        } catch (Exception e) {
            if (e instanceof HttpResponseException) {
                return fromException((HttpResponseException) e);
            }
            throw e instanceof RuntimeException ? (RuntimeException) e : new RuntimeException(e);
        }
    }
}

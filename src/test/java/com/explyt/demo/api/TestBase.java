package com.explyt.demo.api;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.LogConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public abstract class TestBase {
    protected static final String BASE_URI = "http://127.0.0.1:9097";
    protected static final String USERNAME = "superadmin";
    protected static final String PASSWORD = "welcometoklaw";

    protected static String jsessionId = "";
    protected static String sessionId = "";
    protected static Map<String, String> cookies = new HashMap<>();
    protected static String xsrfToken;


    @BeforeAll
    static void setUpRestAssured() {
        RestAssured.baseURI = BASE_URI;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        RestAssured.config = RestAssured.config().logConfig(LogConfig.logConfig().enablePrettyPrinting(true));
        RestAssured.authentication = RestAssured.preemptive().basic(USERNAME, PASSWORD);
    }

    @BeforeAll
    static void loginAndGetSession() {
        Response loginPage = given()
                .get("/login")
                .thenReturn();

        xsrfToken = loginPage.getCookie("XSRF-TOKEN");
        cookies.put("XSRF-TOKEN", xsrfToken);

        Response loginResponse = given()
                .cookies(cookies)
                .contentType(ContentType.URLENC)
                .formParam("username", USERNAME)
                .formParam("password", PASSWORD)
                .header("X-XSRF-TOKEN", xsrfToken)
                .post("/login")
                .thenReturn();

        // set both jsessionId and sessionId to satisfy older tests
        jsessionId = loginResponse.getCookie("JSESSIONID");
        sessionId = jsessionId;
        cookies.put("JSESSIONID", jsessionId);

        RestAssured.requestSpecification = new RequestSpecBuilder()
                .setBaseUri(BASE_URI)
                .addCookies(cookies)
                .build();
    }

    @AfterAll
    static void tearDown() {
        // nothing yet
    }
}

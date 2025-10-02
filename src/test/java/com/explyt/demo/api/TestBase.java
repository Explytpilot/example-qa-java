package com.explyt.demo.api;

import io.restassured.RestAssured;
import io.restassured.config.LogConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

public abstract class TestBase {
    protected static final String BASE_URI = "http://127.0.0.1:9097";
    protected static final String USERNAME = "superadmin";
    protected static final String PASSWORD = "welcometoklaw";

    @BeforeAll
    static void setUpRestAssured() {
        RestAssured.baseURI = BASE_URI;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        RestAssured.config = RestAssured.config().logConfig(LogConfig.logConfig().enablePrettyPrinting(true));
        RestAssured.authentication = RestAssured.preemptive().basic(USERNAME, PASSWORD);
    }

    @AfterAll
    static void tearDown() {
        // nothing yet
    }
}

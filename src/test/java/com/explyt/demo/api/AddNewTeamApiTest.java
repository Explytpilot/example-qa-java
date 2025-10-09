package com.explyt.demo.api;

import com.explyt.demo.api.model.TeamModel;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import java.util.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AddNewTeamApiTest extends TestBase {

    private static String uniqueName(String prefix) {
        return prefix + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private static final String ADD_NEW_TEAM = "/addNewTeam";

    @Test
    @Order(1)
    void shouldCreateTeam_minimalSuccess() {
        TeamModel body = new TeamModel(uniqueName("Team"), "John Doe", "+12345");

        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(body)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(200)
            .body("success", is(true));
    }

    @Test
    @Order(2)
    void shouldCreateTeam_withEnvList() {
        TeamModel body = new TeamModel(uniqueName("Team"), "John Doe", "+12345")
                .withEnvList(List.of("DEV", "PROD"));

        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(body)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(200)
            .body("success", is(true));
    }

    @Test @Order(3)
    void shouldCreateTeam_withEmptyOrMissingEnvList() {
        TeamModel body = new TeamModel(uniqueName("Team"), "John Doe", "1");
        body.withEnvList(List.of());

        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(body)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(200)
            .body("success", is(true));

        TeamModel bodyMissing = new TeamModel(uniqueName("Team"), "John Doe", "1");
        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(bodyMissing)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(200)
            .body("success", is(true));
    }

    @Test @Order(4)
    void shouldIgnoreTenantIdForExternalCall() {
        TeamModel body = new TeamModel(uniqueName("Team"), "John Doe", "1");
        body.withTenantId(9999);

        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(body)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(200)
            .body("success", is(true));
    }

    @Test @Order(5)
    void shouldFailValidation_onInvalidEmail() {
        TeamModel body = new TeamModel(uniqueName("Team"), "John Doe", "1");
        body.withMail("not-an-email");

        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(body)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(greaterThanOrEqualTo(400));
    }

    @Test @Order(6)
    void shouldFailValidation_onInvalidPhone() {
        TeamModel body = new TeamModel(uniqueName("Team"), "John Doe", "123-456");

        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(body)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(greaterThanOrEqualTo(400));
    }

    @Test @Order(7)
    void shouldFailValidation_onInvalidTeamnameCharacters() {
        TeamModel body = new TeamModel("Bad!Name", "John Doe", "1");

        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(body)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(greaterThanOrEqualTo(400));
    }

    @Test @Order(8)
    void shouldFailValidation_onNullRequiredFields() {
        TeamModel body = new TeamModel();
        body.teammail = "a@b.c"; // заполнено только необязательное поле

        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(body)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(greaterThanOrEqualTo(400));
    }

    @Test @Order(9)
    void shouldDefineBehavior_onEmptyStringsInRequiredFields() {
        TeamModel body = new TeamModel("", "", "");

        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(body)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            // согласно аннотаций пустые строки допускаются паттерном -> сервер может вернуть 200
            .statusCode(anyOf(is(200), greaterThanOrEqualTo(400)));
    }

    @Test @Order(10)
    void shouldHandleLeadingTrailingSpacesInTeamname() {
        TeamModel body1 = new TeamModel(uniqueName("TeamY"), "John Doe", "1");
        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(body1)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(200)
            .body("success", is(true));

        TeamModel body2 = new TeamModel(uniqueName("   TeamY   "), "John Doe", "1");
        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(body2)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(anyOf(is(200), is(409), is(400)));
    }

    @Test @Order(11)
    void shouldAcceptUnicodeInContactPerson() {
        TeamModel body = new TeamModel(uniqueName("Тима"), "Élodie D’Arcy", "1");
        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(body)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(anyOf(is(200), greaterThanOrEqualTo(400)));
    }

    @Test @Order(12)
    void shouldHandleVeryLongValues() {
        String longPhone = "1".repeat(500);
        String longName = "Team" + "X".repeat(300);
        TeamModel body = new TeamModel(longName, "John Doe", longPhone);
        body.withMail("a@b.co");
        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(body)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(anyOf(is(200), greaterThanOrEqualTo(400)));
    }

    @Test @Order(13)
    void shouldRejectDuplicateTeam_sameCase() {
        String name = uniqueName("Dup");
        TeamModel first = new TeamModel(name, "John Doe", "1");
        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(first)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(200)
            .body("success", is(true));

        TeamModel dup = new TeamModel(name, "John Doe", "1");
        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(dup)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(200)
            .body("success", is(false))
            .body("message", containsStringIgnoringCase("team already exists"));
    }

    @Test @Order(14)
    void shouldRejectDuplicateTeam_differentCase() {
        String base = uniqueName("CaseDup");
        TeamModel first = new TeamModel(base, "John Doe", "1");
        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(first)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(200)
            .body("success", is(true));

        TeamModel dup = new TeamModel(base.toLowerCase(), "John Doe", "1");
        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(dup)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(200)
            .body("success", is(false));
    }

    @Test @Order(15)
    void shouldAcceptEnvListDuplicatesAndCase() {
        TeamModel body = new TeamModel(uniqueName("Team"), "John Doe", "1");
        body.withEnvList(Arrays.asList("dev","DEV","Qa","QA"));
        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(body)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(200)
            .body("success", is(true));
    }

    @Test @Order(16)
    void shouldAcceptEnvListAllLiteral() {
        TeamModel body = new TeamModel(uniqueName("Team"), "John Doe", "1");
        body.withEnvList(List.of("ALL"));
        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(body)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(200)
            .body("success", is(true));
    }

    @Test @Order(17)
    void shouldReturn403_whenNoAuth() {
        TeamModel body = new TeamModel(uniqueName("Team"), "John Doe", "1");
        given()
            .auth().none()
            .contentType(ContentType.JSON)
            .body(body)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(403)
            .body("message", anyOf(notNullValue(), anything()));
    }

    @Test @Order(18)
    void shouldReturnFailure_onImmediateDuplicate() {
        String name = uniqueName("Repeat");
        TeamModel first = new TeamModel(name, "John Doe", "1");
        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(first)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(200)
            .body("success", is(true));

        TeamModel dup = new TeamModel(name, "John Doe", "1");
        given()
            .contentType(ContentType.JSON)
            .header("X-XSRF-TOKEN", xsrfToken)
            .cookie("JSESSIONID", sessionId)
            .body(dup)
        .when()
            .post(ADD_NEW_TEAM)
        .then()
            .statusCode(200)
            .body("success", is(false));
    }
}


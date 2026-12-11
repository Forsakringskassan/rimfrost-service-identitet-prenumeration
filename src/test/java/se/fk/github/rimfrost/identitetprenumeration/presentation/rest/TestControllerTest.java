package se.fk.github.rimfrost.identitetprenumeration.presentation.rest;

import static io.restassured.RestAssured.given;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import se.fk.github.rimfrost.identitetprenumeration.application.IdentitetUppdateradService;

/** Tests for {@link TestController}. */
@QuarkusTest
class TestControllerTest
{

   @InjectMock
   IdentitetUppdateradService identitetUppdateradService;

   @Test
   @DisplayName("IDPREN-FR-03.1: POST /test/identitet-data-changed returns 204 on valid request")
   void trigger_returns_204_on_valid_request()
   {
      given()
            .contentType(ContentType.JSON)
            .body("{\"individ\":{\"typId\":\"TYP\",\"varde\":\"123\"}}")
            .when()
            .post("/test/identitet-data-changed")
            .then()
            .statusCode(204);

      Mockito.verify(identitetUppdateradService).triggerIdentitetUppdaterad("TYP", "123");
   }

   @ParameterizedTest(name = "{0}")
   @DisplayName("IDPREN-FR-03.3: POST /test/identitet-data-changed returns 400 when individ, typId or varde is missing")
   @CsvSource(delimiter = '|', value =
   {
         "individ saknas            | {}",
         "typId saknas              | {\"individ\":{\"varde\":\"123\"}}",
         "varde saknas              | {\"individ\":{\"typId\":\"TYP\"}}",
         "gammalt format idtyp/idvarde | {\"idtyp\":\"TYP\",\"idvarde\":\"123\"}"
   })
   void trigger_returns_400_on_invalid_request(String fall, String body)
   {
      given()
            .contentType(ContentType.JSON)
            .body(body)
            .when()
            .post("/test/identitet-data-changed")
            .then()
            .statusCode(400);

      Mockito.verifyNoInteractions(identitetUppdateradService);
   }
}

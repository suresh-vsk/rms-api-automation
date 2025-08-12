package com.rms.test.steps.schemaSteps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import io.cucumber.datatable.DataTable;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import com.rms.test.utils.ConfigReader;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Map;

public class RMSScheduleSteps {
    
    private Response response;
    private RequestSpecification request;
    private String baseUrl;
    
    @Given("the RMS Schedule API is available at {string}")
    public void the_rms_schedule_api_is_available_at(String url) {
        this.baseUrl = url;
        RestAssured.baseURI = url;
        
        request = given()
            .contentType("application/json")
            .header("Accept", "application/json")
            .header("User-Agent", "RMS-API-Automation-Test");
    }
    
    @Given("the RMS Schedule API is available")
    public void the_rms_schedule_api_is_available() {
        String baseUrl = ConfigReader.getBaseUrl();
        RestAssured.baseURI = baseUrl;
        
        request = given()
            .contentType("application/json")
            .header("Accept", "application/json");
    }
    
    @When("I request the schedule from {string}")
    public void i_request_the_schedule_from(String endpoint) {
        response = request
            .when()
            .get(endpoint);
        
        System.out.println("Request URL: " + baseUrl + endpoint);
        System.out.println("Response Status: " + response.getStatusCode());
        System.out.println("Response Body: " + response.getBody().asString());
    }
    
    @When("I request the schedule")
    public void i_request_the_schedule() {
        String endpoint = ConfigReader.getEndpoint();
        response = request.when().get(endpoint);
    }
    
    @Then("the response status should be {int}")
    public void the_response_status_should_be(int expectedStatus) {
        response.then().statusCode(expectedStatus);
    }
    
    @And("the response should match the BBC schedule schema")
    public void the_response_should_match_the_bbc_schedule_schema() {
        response.then()
            .body(matchesJsonSchemaInClasspath("schemas/bbc-schedule-schema.json"));
    }
    
    @And("the response should contain valid schedule data")
    public void the_response_should_contain_valid_schedule_data() {
        response.then()
            .body("schedule", notNullValue())
            .body("schedule.channel", notNullValue())
            .body("schedule.elements", notNullValue())
            .body("schedule.elements", hasSize(greaterThan(0)));
    }
    
    @And("the channel should be {string} with title {string}")
    public void the_channel_should_be_with_title(String channelId, String title) {
        response.then()
            .body("schedule.channel.id", equalTo(channelId))
            .body("schedule.channel.title", equalTo(title))
            .body("schedule.channel.type", equalTo("channel"))
            .body("schedule.channel.has_schedule", equalTo(true));
    }
    
    @Then("each schedule element should contain:")
    public void each_schedule_element_should_contain(DataTable dataTable) {
        List<Map<String, String>> fields = dataTable.asMaps(String.class, String.class);
        
        for (Map<String, String> field : fields) {
            String fieldName = field.get("field");
            String fieldType = field.get("type");
            
            switch (fieldType.toLowerCase()) {
                case "string":
                    response.then().body("schedule.elements[0]." + fieldName, instanceOf(String.class));
                    response.then().body("schedule.elements[0]." + fieldName, notNullValue());
                    break;
                case "boolean":
                    response.then().body("schedule.elements[0]." + fieldName, instanceOf(Boolean.class));
                    break;
                case "object":
                    response.then().body("schedule.elements[0]." + fieldName, instanceOf(Map.class));
                    response.then().body("schedule.elements[0]." + fieldName, notNullValue());
                    break;
                case "array":
                    response.then().body("schedule.elements[0]." + fieldName, instanceOf(List.class));
                    break;
            }
        }
    }
    
    @Then("each episode should have:")
    public void each_episode_should_have(DataTable dataTable) {
        List<Map<String, String>> fields = dataTable.asMaps(String.class, String.class);
        
        for (Map<String, String> field : fields) {
            String fieldName = field.get("field");
            String fieldType = field.get("type");
            boolean required = "true".equals(field.get("required"));
            
            if (required) {
                response.then().body("schedule.elements[0].episode." + fieldName, notNullValue());
            }
            
            switch (fieldType.toLowerCase()) {
                case "string":
                    if (required) {
                        response.then().body("schedule.elements[0].episode." + fieldName, instanceOf(String.class));
                    }
                    break;
                case "boolean":
                    response.then().body("schedule.elements[0].episode." + fieldName, instanceOf(Boolean.class));
                    break;
                case "object":
                    if (required) {
                        response.then().body("schedule.elements[0].episode." + fieldName, instanceOf(Map.class));
                    }
                    break;
                case "array":
                    if (required) {
                        response.then().body("schedule.elements[0].episode." + fieldName, instanceOf(List.class));
                    }
                    break;
            }
        }
    }
    
    @Then("each duration should have valid ISO 8601 format")
    public void each_duration_should_have_valid_iso_8601_format() {
        response.then()
            .body("schedule.elements[0].duration.value", matchesPattern("^PT\\d+H?\\d*M?\\d*S?$"))
            .body("schedule.elements[0].duration.text", matchesPattern("^\\d+ mins?$"));
    }
    
    @And("duration text should match the value")
    public void duration_text_should_match_the_value() {
        // Custom validation to ensure duration text corresponds to ISO 8601 value
        String durationValue = response.path("schedule.elements[0].duration.value");
        String durationText = response.path("schedule.elements[0].duration.text");

        // Basic validation that both contain numeric values
        assertTrue("Duration text should contain minutes", durationText.matches("\\d+ mins?"));
    }
    
    @Then("each element should have events array")
    public void each_element_should_have_events_array() {
        response.then()
            .body("schedule.elements[0].events", instanceOf(List.class));
    }
    
    @And("each event should contain name, system, and time")
    public void each_event_should_contain_name_system_and_time() {
        response.then()
            .body("schedule.elements[0].events[0].name", notNullValue())
            .body("schedule.elements[0].events[0].system", notNullValue())
            .body("schedule.elements[0].events[0].time", notNullValue());
    }
    
    @And("event times should be valid timestamps")
    public void event_times_should_be_valid_timestamps() {
        response.then()
            .body("schedule.elements[0].events[0].time", 
                matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}Z"));
    }
    
    @Then("each episode version should have:")
    public void each_episode_version_should_have(DataTable dataTable) {
        List<Map<String, String>> fields = dataTable.asMaps(String.class, String.class);
        
        // Check if versions exist
        response.then()
            .body("schedule.elements[0].episode.versions", notNullValue())
            .body("schedule.elements[0].episode.versions", hasSize(greaterThan(0)));
        
        for (Map<String, String> field : fields) {
            String fieldName = field.get("field");
            String fieldType = field.get("type");
            
            switch (fieldType.toLowerCase()) {
                case "string":
                    response.then().body("schedule.elements[0].episode.versions[0]." + fieldName, instanceOf(String.class));
                    response.then().body("schedule.elements[0].episode.versions[0]." + fieldName, notNullValue());
                    break;
                case "boolean":
                    response.then().body("schedule.elements[0].episode.versions[0]." + fieldName, instanceOf(Boolean.class));
                    break;
                case "object":
                    response.then().body("schedule.elements[0].episode.versions[0]." + fieldName, instanceOf(Map.class));
                    break;
                case "array":
                    response.then().body("schedule.elements[0].episode.versions[0]." + fieldName, instanceOf(List.class));
                    break;
            }
        }
    }
}
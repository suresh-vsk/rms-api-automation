Feature: RMS Schedule API Schema Validation

  Background:
    Given the RMS Schedule API is available

  Scenario: Validate complete schedule response structure
    When I request the schedule
    Then the response status should be 200
    And the response should match the BBC schedule schema
    And the response should contain valid schedule data
    And the channel should be "bbc_one_london" with title "BBC One"

  Scenario: Validate schedule elements have all required fields
    When I request the schedule from "/ibltest"
    Then each schedule element should contain:
      | field               | type    |
      | id                  | string  |
      | scheduled_start     | string  |
      | scheduled_end       | string  |
      | duration            | object  |
      | transmission_start  | string  |
      | transmission_end    | string  |
      | blanked            | boolean |
      | repeat             | boolean |
      | episode            | object  |
      | episode_id         | string  |
      | version_id         | string  |
      | service_id         | string  |
      | channel_title      | string  |
      | type               | string  |
      | events             | array   |

  Scenario: Validate episode information structure
    When I request the schedule from "/ibltest"
    Then each episode should have:
      | field       | type    | required |
      | id          | string  | true     |
      | live        | boolean | false    |
      | type        | string  | true     |
      | title       | string  | true     |
      | images      | object  | false    |
      | labels      | object  | false    |
      | signed      | boolean | false    |
      | status      | string  | true     |
      | versions    | array   | false    |

  Scenario: Validate duration format and content
    When I request the schedule from "/ibltest"
    Then each duration should have valid ISO 8601 format
    And duration text should match the value

  Scenario: Validate event tracking data
    When I request the schedule from "/ibltest"
    Then each element should have events array
    And each event should contain name, system, and time
    And event times should be valid timestamps

  Scenario: Validate version information
    When I request the schedule from "/ibltest"
    Then each episode version should have:
      | field                    | type    |
      | id                       | string  |
      | type                     | string  |
      | kind                     | string  |
      | events                   | array   |
      | download                 | boolean |
      | duration                 | object  |
      | availability             | object  |
      | first_broadcast          | string  |
      | first_broadcast_date_time| string  |
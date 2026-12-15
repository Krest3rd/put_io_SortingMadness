package pl.put.poznan.sorter.rest;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.put.poznan.sorter.app.SortingMadnessApplication;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.hamcrest.Matchers.everyItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = SortingMadnessApplication.class)
@AutoConfigureMockMvc
@DisplayName("SortingMadnessController — testy integracyjne REST API")
class SortingMadnessControllerIntegrationTest {

        @Autowired
        private MockMvc mockMvc;

        @Test
        @DisplayName("POST /sort powinien posortować liczby rosnąco i zwrócić pełną strukturę JSON")
        void shouldSortIntegersAscending() throws Exception {
                String requestBody = "{"
                                + "\"data\": [5, 1, 4, 2, 3],"
                                + "\"algorithms\": [\"merge\"],"
                                + "\"options\": {\"order\": \"ASC\"}"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isOk())
                                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.results", hasSize(1)))
                                .andExpect(jsonPath("$.results[0].algorithm", is("merge")))
                                .andExpect(jsonPath("$.results[0].sorted_data", contains(1, 2, 3, 4, 5)))
                                .andExpect(jsonPath("$.results[0].execution_time_ms", greaterThanOrEqualTo(0.0)))
                                .andExpect(jsonPath("$.results[0].iterations_used", greaterThanOrEqualTo(0)))
                                .andExpect(jsonPath("$.results[0].limit_reached", is(false)));
        }

        @Test
        @DisplayName("POST /sort powinien posortować liczby malejąco (DESC)")
        void shouldSortIntegersDescending() throws Exception {
                String requestBody = "{"
                                + "\"data\": [3, 1, 5, 2, 4],"
                                + "\"algorithms\": [\"heap\"],"
                                + "\"options\": {\"order\": \"DESC\"}"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.results[0].algorithm", is("heap")))
                                .andExpect(jsonPath("$.results[0].sorted_data", contains(5, 4, 3, 2, 1)));
        }

        @Test
        @DisplayName("POST /sort powinien posortować napisy (String)")
        void shouldSortStrings() throws Exception {
                String requestBody = "{"
                                + "\"data\": [\"pear\", \"apple\", \"orange\", \"banana\"],"
                                + "\"algorithms\": [\"quick\"],"
                                + "\"options\": {\"order\": \"ASC\"}"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.results[0].algorithm", is("quick")))
                                .andExpect(jsonPath("$.results[0].sorted_data",
                                                contains("apple", "banana", "orange", "pear")));
        }

        @Test
        @DisplayName("POST /sort powinien uruchomić wiele wskazanych algorytmów w tablicy algorithms")
        void shouldExecuteMultipleAlgorithmsFromArray() throws Exception {
                String requestBody = "{"
                                + "\"data\": [4, 2, 5, 1, 3],"
                                + "\"algorithms\": [\"quick\", \"merge\"],"
                                + "\"options\": {\"order\": \"ASC\"}"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.results", hasSize(2)))
                                .andExpect(jsonPath("$.results[0].algorithm", is("quick")))
                                .andExpect(jsonPath("$.results[0].sorted_data", contains(1, 2, 3, 4, 5)))
                                .andExpect(jsonPath("$.results[1].algorithm", is("merge")))
                                .andExpect(jsonPath("$.results[1].sorted_data", contains(1, 2, 3, 4, 5)));
        }

        @Test
        @DisplayName("POST /sort powinien posortować obiekty JSON po wskazanym polu (property)")
        void shouldSortJsonObjectsByProperty() throws Exception {
                String requestBody = "{"
                                + "\"data\": ["
                                + "  {\"name\": \"Charlie\", \"age\": 35},"
                                + "  {\"name\": \"Alice\", \"age\": 22},"
                                + "  {\"name\": \"Bob\", \"age\": 28}"
                                + "],"
                                + "\"algorithms\": [\"merge\"],"
                                + "\"options\": {\"order\": \"ASC\", \"property\": \"age\"}"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.results[0].sorted_data[0].name", is("Alice")))
                                .andExpect(jsonPath("$.results[0].sorted_data[0].age", is(22)))
                                .andExpect(jsonPath("$.results[0].sorted_data[1].name", is("Bob")))
                                .andExpect(jsonPath("$.results[0].sorted_data[2].name", is("Charlie")));
        }

        @Test
        @DisplayName("POST /sort powinien obsłużyć limit iteracji (maxIterations)")
        void shouldRespectMaxIterationsLimit() throws Exception {
                String requestBody = "{"
                                + "\"data\": [5, 4, 3, 2, 1],"
                                + "\"algorithms\": [\"bubble\"],"
                                + "\"options\": {\"order\": \"ASC\", \"maxIterations\": 1}"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.results[0].algorithm", is("bubble")))
                                .andExpect(jsonPath("$.results[0].iterations_used", is(1)))
                                .andExpect(jsonPath("$.results[0].limit_reached", is(true)));
        }

        @Test
        @DisplayName("POST /sort powinien działać poprawnie bez podanego obiektu options")
        void shouldSortWithDefaultOptionsWhenOptionsOmitted() throws Exception {
                String requestBody = "{"
                                + "\"data\": [4, 2, 3, 1],"
                                + "\"algorithms\": [\"insertion\"]"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.results", hasSize(1)))
                                .andExpect(jsonPath("$.results[0].algorithm", is("insertion")))
                                .andExpect(jsonPath("$.results[0].sorted_data", contains(1, 2, 3, 4)));
        }

        @Test
        @DisplayName("POST /sort z specialMode='all' powinien zwrócić wyniki wszystkich zarejestrowanych strategii")
        void shouldExecuteAllAlgorithms() throws Exception {
                String requestBody = "{"
                                + "\"data\": [5, 2, 3, 1],"
                                + "\"specialMode\": \"all\","
                                + "\"options\": {\"order\": \"ASC\"}"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.results", hasSize(greaterThanOrEqualTo(5))))
                                .andExpect(jsonPath("$.results[*].algorithm",
                                                hasItems("bubble", "insertion", "merge", "heap", "quick")))
                                .andExpect(jsonPath("$.results[*].sorted_data", everyItem(contains(1, 2, 3, 5))));
        }

        @Test
        @DisplayName("POST /sort z specialMode='auto' powinien wybrać i uruchomić strategię")
        void shouldExecuteAutoSelectedAlgorithm() throws Exception {
                String requestBody = "{"
                                + "\"data\": [5, 2, 3, 1],"
                                + "\"specialMode\": \"auto\","
                                + "\"options\": {\"order\": \"ASC\"}"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.results", hasSize(1)))
                                .andExpect(jsonPath("$.results[0].sorted_data", contains(1, 2, 3, 5)));
        }

        @Test
        @DisplayName("POST /sort powinien zwrócić 400 gdy podano jednocześnie specialMode oraz algorithms")
        void shouldReturn400WhenBothSpecialModeAndAlgorithmsProvided() throws Exception {
                String requestBody = "{"
                                + "\"data\": [3, 1, 2],"
                                + "\"specialMode\": \"auto\","
                                + "\"algorithms\": [\"merge\"]"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status", is(400)))
                                .andExpect(jsonPath("$.error", containsString("not both")));
        }

        @Test
        @DisplayName("POST /sort powinien zwrócić 400 gdy brakuje zarówno specialMode jak i algorithms")
        void shouldReturn400WhenNeitherSpecialModeNorAlgorithmsProvided() throws Exception {
                String requestBody = "{"
                                + "\"data\": [3, 1, 2]"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status", is(400)))
                                .andExpect(jsonPath("$.error", notNullValue()));
        }

        @Test
        @DisplayName("POST /sort powinien zwrócić 400 dla pustej listy data")
        void shouldReturn400WhenDataIsEmpty() throws Exception {
                String requestBody = "{"
                                + "\"data\": [],"
                                + "\"algorithms\": [\"merge\"]"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status", is(400)))
                                .andExpect(jsonPath("$.error", containsString("empty")));
        }

        @Test
        @DisplayName("POST /sort powinien zwrócić 400 gdy brakuje pola data")
        void shouldReturn400WhenDataIsMissing() throws Exception {
                String requestBody = "{\"algorithms\": [\"merge\"]}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status", is(400)))
                                .andExpect(jsonPath("$.error", notNullValue()));
        }

        @Test
        @DisplayName("POST /sort powinien zwrócić 400 dla nieistniejącego algorytmu")
        void shouldReturn400ForUnknownAlgorithm() throws Exception {
                String requestBody = "{"
                                + "\"data\": [3, 1, 2],"
                                + "\"algorithms\": [\"unknown_algo\"]"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status", is(400)))
                                .andExpect(jsonPath("$.error", notNullValue()));
        }

        @Test
        @DisplayName("POST /sort powinien zwrócić 400 dla niespójnych typów danych")
        void shouldReturn400ForInconsistentDataTypes() throws Exception {
                String requestBody = "{"
                                + "\"data\": [1, \"two\", 3],"
                                + "\"algorithms\": [\"merge\"],"
                                + "\"options\": {\"order\": \"ASC\"}"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status", is(400)))
                                .andExpect(jsonPath("$.error", containsString("Inconsistent")));
        }

        @Test
        @DisplayName("POST /sort powinien zwrócić 400 gdy property wskazano dla wartości skalarnych")
        void shouldReturn400WhenPropertyUsedWithScalars() throws Exception {
                String requestBody = "{"
                                + "\"data\": [1, 2, 3],"
                                + "\"algorithms\": [\"merge\"],"
                                + "\"options\": {\"order\": \"ASC\", \"property\": \"age\"}"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status", is(400)))
                                .andExpect(jsonPath("$.error", containsString("property")));
        }

        @Test
        @DisplayName("POST /sort powinien zwrócić 400 gdy w jednym z obiektów brakuje pola property")
        void shouldReturn400WhenPropertyMissingInElement() throws Exception {
                String requestBody = "{"
                                + "\"data\": [{\"age\": 20}, {\"name\": \"NoAge\"}],"
                                + "\"algorithms\": [\"merge\"],"
                                + "\"options\": {\"order\": \"ASC\", \"property\": \"age\"}"
                                + "}";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status", is(400)))
                                .andExpect(jsonPath("$.error", containsString("Missing property")));
        }

        @Test
        @DisplayName("POST /sort powinien zwrócić 400 dla uszkodzonego JSON-a")
        void shouldReturn400ForMalformedJson() throws Exception {
                String malformedJson = "{ \"data\": [1, 2, 3 ";

                mockMvc.perform(post("/sort")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(malformedJson))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status", is(400)))
                                .andExpect(jsonPath("$.error", is("Malformed JSON request body")));
        }

        @Test
        @DisplayName("GET /sort powinien zwrócić 405 Method Not Allowed")
        void shouldReturn405ForUnsupportedHttpMethod() throws Exception {
                mockMvc.perform(get("/sort"))
                                .andExpect(status().isMethodNotAllowed())
                                .andExpect(jsonPath("$.status", is(405)))
                                .andExpect(jsonPath("$.error", startsWith("Method not supported")));
        }
}
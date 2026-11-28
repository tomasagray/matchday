/*
 * Copyright (c) 2022.
 *
 * This file is part of Matchday.
 *
 * Matchday is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Matchday is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Matchday.  If not, see <http://www.gnu.org/licenses/>.
 *//*


   package net.tomasbot.matchday.unit.api.controller;

   import static org.assertj.core.api.Assertions.assertThat;
   import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

   import java.io.IOException;
   import java.util.ArrayList;
   import java.util.List;
   import java.util.UUID;
   import java.util.stream.Collectors;
   import java.util.stream.IntStream;
   import net.tomasbot.matchday.TestDataCreator;
   import net.tomasbot.matchday.api.resource.TeamResource;
   import net.tomasbot.matchday.model.Event;
   import net.tomasbot.matchday.model.Match;
   import net.tomasbot.matchday.model.Team;
   import org.apache.logging.log4j.LogManager;
   import org.apache.logging.log4j.Logger;
   import org.jetbrains.annotations.NotNull;
   import org.junit.jupiter.api.*;
   import org.springframework.beans.factory.annotation.Autowired;
   import org.springframework.boot.test.context.SpringBootTest;
   import org.springframework.boot.test.web.server.LocalServerPort;
   import org.springframework.hateoas.CollectionModel;
   import org.springframework.http.ResponseEntity;
   import org.springframework.test.annotation.DirtiesContext;
   import org.springframework.test.web.servlet.MockMvc;
   import org.springframework.test.web.servlet.client.RestTestClient;

   @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
   @DisplayName("Team REST controller integration test")
   @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
   @TestInstance(TestInstance.Lifecycle.PER_CLASS)
   class TeamControllerTest {

     private static final Logger logger = LogManager.getLogger(TeamControllerTest.class);
     private static final String NAME = "TeamControllerTest ";
     private static final List<Event> testMatches = new ArrayList<>();
     private static List<Team> testTeams;
     private static TestDataCreator testDataCreator;

     @Autowired private MockMvc mockMvc;

     private RestTestClient testClient;
     @LocalServerPort private int port;

     @BeforeAll
     static void setup(@Autowired TestDataCreator testDataCreator) {
       TeamControllerTest.testDataCreator = testDataCreator;
       TeamControllerTest.testTeams =
               IntStream.range(0, 10)
                       .mapToObj(
                               i -> {
                                 final Match testMatch = testDataCreator.createTestMatch(NAME + i);
                                 testMatches.add(testMatch);
                                 return testMatch;
                               })
                       .map(Match::getHomeTeam)
                       .collect(Collectors.toList());
     }

     @AfterAll
     static void tearDown() throws IOException {
       testMatches.forEach(
               event -> {
                 logger.info("Deleting test Match: {}", event);
                 testDataCreator.deleteTestEvent(event);
               });
       TestDataCreator.deleteGeneratedMatchArtwork(testMatches);
     }

     @BeforeEach
     void beforeEach() {
       testClient =
               RestTestClient.bindTo(mockMvc)
                       .baseUrl("/")
                       .defaultHeader("ContentType", APPLICATION_JSON_VALUE)
                       .build();
     }

     @Test
     @DisplayName("Validate retrieval of all Teams via REST controller")
     void fetchAllTeams(@NotNull TeamResource resource) {
       // given
       String url = "http://localhost:" + port + "/api/v1/teams/";
       logger.info("Testing TeamResource: {}", resource);

       testClient.get().uri(url).exchange().expectStatus().isOk().expectBody(List.class).consumeWith(t -> {
         List<?> teams = t.getResponseBody();
         logger.info("Got teams: {}", teams);
       });
     }

     @Test
     @DisplayName("Validate retrieval of Team from database via REST controller by name")
     void fetchTeamByName(@NotNull Team team) {
   //    final UUID teamName = team.getId();
   //
   //    final ResponseEntity<TeamResource> response = getTeam(teamName);
   //    logger.info("Got Team: {}", response);
   //
   //    assertThat(response).isNotNull();
   //    assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
   //
   //    final TeamResource teamResource = response.getBody();
   //    logger.info("Got TeamResource: {}", teamResource);
   //    assertThat(teamResource).isNotNull();
   //    assertThat(teamResource.getId()).isEqualTo(teamName);
     }

     @Test
     @DisplayName("Validate retrieval of Events related to a specific Team")
     void fetchEventsForTeam() {
   //    UUID teamId = team.getId();
   //    String url = String.format("http://localhost:%d/api/v1/teams/team/%s", port, teamId);
   //    logger.info("Getting Events for Team: {} @ URL: {}", teamId, url);

   //    testClient.get().uri(url).exchange().expectStatus().isOk().expectBody(CollectionModel.class);
     }
   }

   */

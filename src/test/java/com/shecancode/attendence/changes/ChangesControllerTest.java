package com.shecancode.attendence.changes;

import com.shecancode.attendence.auth.security.AccessDeniedHandlerImpl;
import com.shecancode.attendence.auth.security.AuthEntryPoint;
import com.shecancode.attendence.auth.security.JwtService;
import com.shecancode.attendence.auth.security.SecurityConfig;
import com.shecancode.attendence.registration.service.TrainerCohortAssignmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ChangesController.class)
@Import({SecurityConfig.class, AuthEntryPoint.class, AccessDeniedHandlerImpl.class, ChangeFeed.class})
class ChangesControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ChangeFeed feed;

    @MockBean private JwtService jwtService;
    @MockBean private UserDetailsService userDetailsService;
    @MockBean private TrainerCohortAssignmentService trainerCohortAssignmentService;

    @Test
    void needsASignIn() throws Exception {
        mockMvc.perform(get("/api/v1/changes")).andExpect(status().isUnauthorized());
    }

    @Test
    void everyRoleCanAsk() throws Exception {
        for (String role : List.of("ADMIN", "TRAINER", "FINANCE", "STUDENT")) {
            mockMvc.perform(get("/api/v1/changes").with(user("someone").roles(role)))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void onlyTheTopicThatChangedMoves() throws Exception {
        long students = feed.version(ChangeTopic.STUDENTS);
        long cohorts = feed.version(ChangeTopic.COHORTS);
        feed.changed(ChangeTopic.STUDENTS);

        mockMvc.perform(get("/api/v1/changes").with(user("someone").roles("ADMIN")))
                .andExpect(jsonPath("$.instance").value(feed.instance()))
                .andExpect(jsonPath("$.versions.students").value(students + 1))
                .andExpect(jsonPath("$.versions.cohorts").value(cohorts))
                .andExpect(jsonPath("$.versions.length()").value(5));
    }
}

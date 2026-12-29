package com.example.scaffold;

import static org.hamcrest.Matchers.aMapWithSize;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class GreetingControllerTest {
  @Autowired private MockMvc mvc;

  @Test
  void returnsDefaultGreeting() throws Exception {
    mvc.perform(get("/api/greeting"))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$", aMapWithSize(1)))
        .andExpect(jsonPath("$.message").value("Hello, World!"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"Vue", "  Vue  ", "\tVue\n", "\u2003Vue\u2003"})
  void trimsNames(String name) throws Exception {
    mvc.perform(get("/api/greeting").param("name", name))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.message").value("Hello, Vue!"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", " ", "\t\n", "\u2003"})
  void rejectsBlankNames(String name) throws Exception {
    mvc.perform(get("/api/greeting").param("name", name))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.title", not(blankOrNullString())))
        .andExpect(jsonPath("$.detail", containsString("empty")))
        .andExpect(jsonPath("$.trace").doesNotExist())
        .andExpect(jsonPath("$.exception").doesNotExist())
        .andExpect(jsonPath("$.message").doesNotExist());
  }

  @ParameterizedTest
  @ValueSource(strings = {"a", "\uD83D\uDE00"})
  void acceptsFortyCodePoints(String character) throws Exception {
    String name = character.repeat(40);
    mvc.perform(get("/api/greeting").param("name", " " + name + " "))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.message").value("Hello, " + name + "!"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"a", "\uD83D\uDE00"})
  void rejectsFortyOneCodePoints(String character) throws Exception {
    mvc.perform(get("/api/greeting").param("name", character.repeat(41)))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.title", not(blankOrNullString())))
        .andExpect(jsonPath("$.detail", containsString("40")))
        .andExpect(jsonPath("$.trace").doesNotExist())
        .andExpect(jsonPath("$.exception").doesNotExist())
        .andExpect(jsonPath("$.message").doesNotExist());
  }
}

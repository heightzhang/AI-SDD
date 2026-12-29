package com.example.scaffold;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class GreetingController {
  @GetMapping("/api/greeting")
  GreetingResponse greeting(@RequestParam(required = false) String name) {
    String normalized = name == null ? "World" : name.strip();
    if (normalized.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name must not be empty.");
    }
    if (normalized.codePointCount(0, normalized.length()) > 40) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Name must contain at most 40 Unicode code points.");
    }
    return new GreetingResponse("Hello, " + normalized + "!");
  }

  record GreetingResponse(String message) {}
}

package com.devtiro.tickets;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import static org.mockito.Mockito.mock;

@SpringBootTest
@Import(TicketsApplicationTests.TestSecurityConfiguration.class)
class TicketsApplicationTests {

  @Test
  void contextLoads() {
  }

  @TestConfiguration
  static class TestSecurityConfiguration {

    @Bean
    JwtDecoder jwtDecoder() {
      return mock(JwtDecoder.class);
    }
  }

}

package de.caritas.cob.userservice.api.helper;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import de.caritas.cob.userservice.api.exception.httpresponses.BadRequestException;
import java.util.Locale;
import org.junit.Test;

/** unit tests for {@link RegistrationUrlValidator}. */
public class RegistrationUrlValidatorTest {

  @Test
  public void isValid_Should_accept_When_uppercaseHostAndTurkishDefaultLocale() {
    var defaultLocale = Locale.getDefault();
    try {
      // the Turkish locale lowercases "I" to a dotless "ı"
      Locale.setDefault(new Locale("tr", "TR"));
      assertTrue(RegistrationUrlValidator.isValid("HTTPS://WWW.DIAKONIE.ONLINEBERATUNG.NET/x"));
    } finally {
      Locale.setDefault(defaultLocale);
    }
  }

  @Test
  public void isValid_Should_accept_When_domainOrSubdomainOverHttps() {
    assertTrue(RegistrationUrlValidator.isValid("https://diakonie.onlineberatung.net"));
    assertTrue(
        RegistrationUrlValidator.isValid("https://diakonie.onlineberatung.net/registration"));
    assertTrue(
        RegistrationUrlValidator.isValid(
            "https://www.diakonie.onlineberatung.net/registration?aid=1739"));
    assertTrue(RegistrationUrlValidator.isValid("HTTPS://WWW.DIAKONIE.ONLINEBERATUNG.NET/x"));
  }

  @Test
  public void isValid_Should_reject_When_lookAlikeBypassOrNoHttps() {
    var invalid =
        new String[] {
          // missing/other scheme
          "diakonie.onlineberatung.net",
          "http://diakonie.onlineberatung.net",
          // subdomain-suffix, prefix and path tricks
          "https://diakonie.onlineberatung.net.something-bad.com",
          "https://something-bad-diakonie.onlineberatung.net",
          "https://something-bad.com/diakonie.onlineberatung.net",
          // user-info tricks
          "https://diakonie.onlineberatung.net@something-bad.com",
          "https://diakonie.onlineberatung.net:@something-bad.com",
          // other domains, incl. the parent domain and other tenants
          "https://www.diakonie.de",
          "https://onlineberatung.net",
          "https://caritas.onlineberatung.net",
          // blank
          "",
          "   "
        };
    for (var url : invalid) {
      assertFalse("expected invalid: " + url, RegistrationUrlValidator.isValid(url));
    }
  }

  @Test
  public void isValid_Should_reject_When_null() {
    assertFalse(RegistrationUrlValidator.isValid(null));
  }

  @Test
  public void validate_Should_notThrow_When_valid() {
    RegistrationUrlValidator.validate("https://diakonie.onlineberatung.net/registration");
  }

  @Test(expected = BadRequestException.class)
  public void validate_Should_throwBadRequest_When_invalid() {
    RegistrationUrlValidator.validate("https://diakonie.onlineberatung.net@something-bad.com");
  }
}

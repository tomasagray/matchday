package net.tomasbot.matchday.api.validation;

import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;
import org.springframework.stereotype.Component;

@Component
public class CountryNameValidator {

  private static final int MAX_NAME_LEN = 256;
  private static final Pattern ILLEGAL_CHARS =
      Pattern.compile("SELECT|UPDATE|DELETE|CREATE|ALTER|DROP", Pattern.CASE_INSENSITIVE);

  public String validate(@Nullable String name) {
    // name is blank
    if (name == null || name.isBlank())
      throw new IllegalArgumentException("Country name cannot be null or blank");

    // name too long
    if (name.length() > MAX_NAME_LEN) throw new IllegalArgumentException("Country name too long");

    // SQL injection
    Matcher matcher = ILLEGAL_CHARS.matcher(name);
    if (matcher.find()) {
      // TODO: log security context, SQL injection attempt
      throw new IllegalArgumentException("Illegal country name: " + name);
    }

    // TODO: ensure Path Traversal sink is mitigated
    byte[] bytes = name.getBytes(StandardCharsets.UTF_8);
    return new String(bytes, StandardCharsets.UTF_8);
  }
}

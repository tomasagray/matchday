package net.tomasbot.matchday.startup;

import static net.tomasbot.matchday.config.SecurityConfig.MIN_PASS_LEN;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.tomasbot.matchday.config.SecurityConfig;
import net.tomasbot.matchday.config.SecurityConfig.Roles;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Component;

@Component
@Profile({"production", "dev-persistent"})
public class CreateAdmin implements CommandLineRunner {

  private static final Logger logger = LogManager.getLogger(CreateAdmin.class);

  private final UserDetailsManager detailsManager;
  private final PasswordEncoder encoder;

  @Value("${ADMIN_PASSWORD_LOCATION}")
  private Path adminPasswordLocation;

  public CreateAdmin(UserDetailsManager detailsManager, PasswordEncoder encoder) {
    this.detailsManager = detailsManager;
    this.encoder = encoder;
  }

  /**
   * Reads and validates admin password from the location given by adminPasswordLocation
   *
   * @return The administrator's password
   * @throws IOException If password cannot be read or is invalid
   */
  private @NonNull String readAdminPassword() throws IOException {
    // read password from disk and trim whitespace
    final String password = Files.readString(adminPasswordLocation, StandardCharsets.UTF_8).trim();

    // validate password
    if (password.isBlank()) throw new IOException("Admin password cannot be blank");
    if (password.length() < MIN_PASS_LEN)
      throw new IOException(
          String.format("Admin password must be at least %d characters", MIN_PASS_LEN));

    return password;
  }

  @Override
  public void run(String @NonNull ... args) throws Exception {
    logger.info("Checking for admin user...");

    // create admin user if none exists
    if (!detailsManager.userExists(SecurityConfig.ADMIN)) {
      logger.warn("Admin user not found; creating...");

      final String password = readAdminPassword();
      UserDetails admin =
          User.builder()
              .username(SecurityConfig.ADMIN)
              .password(encoder.encode(password))
              .roles(Roles.ADMIN.name(), Roles.USER.name())
              .build();
      detailsManager.createUser(admin);

      logger.info("Admin user successfully created.");
    } else logger.info("Admin user found.");
  }
}

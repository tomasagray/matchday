package net.tomasbot.matchday.api.service;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import net.tomasbot.matchday.api.controller.admin.LogLevelController;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggerConfiguration;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.stereotype.Service;

@Service
public class LoggingLevelService {

  public static final String LOG_CONFIG = "net.tomasbot.matchday";
  public static final LogLevel DEFAULT_LEVEL = LogLevel.INFO;

  private static final Logger logger = LogManager.getLogger(LoggingLevelService.class);

  private final LoggingSystem loggingSystem;
  private final List<LogLevel> supportedLevels;

  public LoggingLevelService() {
    this.loggingSystem = LoggingSystem.get(LogLevelController.class.getClassLoader());
    this.supportedLevels = getSupportedLogLevels(this.loggingSystem);
  }

  private static @NonNull @Unmodifiable List<LogLevel> getSupportedLogLevels(
      @NotNull LoggingSystem loggingSystem) {
    return loggingSystem.getSupportedLogLevels().stream()
        .sorted(Comparator.comparing(LogLevel::ordinal).reversed())
        .toList();
  }

  @Contract("null -> fail")
  private @NonNull LogLevel validateLogLevel(String _level_) {
    if (_level_ == null || _level_.isBlank()) throw new IllegalArgumentException("Empty log level");

    if (_level_.length() > 10) throw new IllegalArgumentException("Implausible log level");

    // ensure we are not tripped up by whitespace
    String level = _level_.trim();
    LogLevel lvl = LogLevel.valueOf(level);
    if (!supportedLevels.contains(lvl))
      throw new IllegalArgumentException("Log level not supported: " + level);

    return lvl;
  }

  public Collection<LogLevel> getSupportedLevels() {
    return this.supportedLevels;
  }

  public LogLevel getLoggingLevel() {
    LoggerConfiguration configuration = loggingSystem.getLoggerConfiguration(LOG_CONFIG);
    if (configuration == null) throw new IllegalStateException("Logging system not configured!");

    LogLevel level = configuration.getConfiguredLevel();
    return level == null ? DEFAULT_LEVEL : level;
  }

  public LogLevel setLoggingLevel(String _level_) {
    LogLevel logLevel = validateLogLevel(_level_); // trimmed

    logger.info("Setting [{}] log level to: {}", LOG_CONFIG, logLevel);
    loggingSystem.setLogLevel(LOG_CONFIG, logLevel);

    return logLevel;
  }
}

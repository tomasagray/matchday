package net.tomasbot.matchday.api.controller.admin;

import java.util.Collection;
import net.tomasbot.matchday.api.request.LogLevelRequest;
import net.tomasbot.matchday.api.resource.LogLevelResource;
import net.tomasbot.matchday.api.resource.LogLevelResource.LogLevelModeller;
import net.tomasbot.matchday.api.service.LoggingLevelService;
import org.springframework.boot.logging.LogLevel;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LogLevelController {

  private final LoggingLevelService loggingLevelService;
  private final LogLevelModeller levelModeller;

  public LogLevelController(
      LoggingLevelService loggingLevelService, LogLevelModeller levelModeller) {
    this.loggingLevelService = loggingLevelService;
    this.levelModeller = levelModeller;
  }

  @GetMapping("/admin/logging/supported-levels")
  public ResponseEntity<CollectionModel<LogLevelResource>> getSupportedLogLevels() {
    Collection<LogLevel> levels = loggingLevelService.getSupportedLevels();
    CollectionModel<LogLevelResource> model = levelModeller.toCollectionModel(levels);

    return ResponseEntity.ok(model);
  }

  @GetMapping("/admin/logging/level")
  public ResponseEntity<LogLevelResource> getMatchdayLogLevel() {
    LogLevel level = loggingLevelService.getLoggingLevel();
    LogLevelResource model = levelModeller.toModel(level);

    return ResponseEntity.ok(model);
  }

  @PatchMapping("/admin/logging/level")
  public ResponseEntity<LogLevelResource> setMatchdayLogLevel(@RequestBody LogLevelRequest request) {
    LogLevel level = loggingLevelService.setLoggingLevel(request.level());
    LogLevelResource model = levelModeller.toModel(level);

    return ResponseEntity.ok(model);
  }
}

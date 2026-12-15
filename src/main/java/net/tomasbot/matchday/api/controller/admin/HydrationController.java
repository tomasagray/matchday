package net.tomasbot.matchday.api.controller.admin;

import net.tomasbot.matchday.api.service.admin.BackupService;
import net.tomasbot.matchday.api.service.admin.HydrationService;
import net.tomasbot.matchday.common.JsonParser;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/system")
public class HydrationController {

  private final BackupService backupService;

  public HydrationController(BackupService backupService) {
    this.backupService = backupService;
  }

  // TODO: have these methods return status reports

  @PostMapping(value = "/dehydration", produces = MediaType.APPLICATION_JSON_VALUE)
  @ResponseBody
  public String dehydrateSystem() {
    return JsonParser.toJson(backupService.dehydrate(), HydrationService.SystemImage.class);
  }

  @PostMapping(value = "/rehydration", consumes = MediaType.APPLICATION_JSON_VALUE)
  public void rehydrateSystem(@RequestBody String systemImage) {
    backupService.rehydrateFrom(
        JsonParser.fromJson(systemImage, HydrationService.SystemImage.class));
  }
}

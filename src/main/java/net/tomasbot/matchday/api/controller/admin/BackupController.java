package net.tomasbot.matchday.api.controller.admin;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import net.tomasbot.matchday.api.resource.RestorePointResource;
import net.tomasbot.matchday.api.resource.RestorePointResource.RestorePointResourceModeller;
import net.tomasbot.matchday.api.service.admin.BackupService;
import net.tomasbot.matchday.model.RestorePoint;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/restore-points")
public class BackupController {

  private final BackupService backupService;
  private final RestorePointResourceModeller restorePointModeller;

  public BackupController(
      BackupService backupService, RestorePointResourceModeller restorePointModeller) {
    this.backupService = backupService;
    this.restorePointModeller = restorePointModeller;
  }

  @GetMapping(
      value = {"", "/"},
      produces = MediaType.APPLICATION_JSON_VALUE)
  public CollectionModel<RestorePointResource> getAllRestorePoints() {
    List<RestorePoint> restorePoints = backupService.fetchAllRestorePoints();
    return restorePointModeller.toCollectionModel(restorePoints);
  }

  @PostMapping(value = "/restore-point", produces = MediaType.APPLICATION_JSON_VALUE)
  public RestorePointResource createRestorePoint() throws IOException {
    RestorePoint restorePoint = backupService.createRestorePoint();
    return restorePointModeller.toModel(restorePoint);
  }

  @PostMapping(
      value = "/restore-point/{restorePointId}/restoration",
      produces = MediaType.APPLICATION_JSON_VALUE)
  public RestorePointResource restoreSystem(@PathVariable UUID restorePointId)
      throws SQLException, IOException {
    RestorePoint restorePoint = backupService.restoreSystem(restorePointId);
    return restorePointModeller.toModel(restorePoint);
  }

  @GetMapping(value = "/restore-point/{restorePointId}/download", produces = "application/zip")
  public byte[] downloadRestorePoint(@PathVariable UUID restorePointId) throws IOException {
    return backupService.readBackupArchive(restorePointId);
  }

  @DeleteMapping(
      value = "/restore-point/{restorePointId}",
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<RestorePointResource> deleteRestorePoint(@PathVariable UUID restorePointId)
      throws IOException {
    return backupService
        .deleteRestorePoint(restorePointId)
        .map(restorePointModeller::toModel)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }
}

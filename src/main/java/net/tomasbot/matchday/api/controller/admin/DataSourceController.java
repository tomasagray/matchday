/*
 * Copyright (c) 2022.
 *
 * This file is part of Matchday.
 *
 * Matchday is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Matchday is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Matchday.  If not, see <http://www.gnu.org/licenses/>.
 */

package net.tomasbot.matchday.api.controller.admin;

import static net.tomasbot.matchday.api.resource.DataSourceResource.DataSourceResourceAssembler;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.UUID;
import lombok.Data;
import net.tomasbot.matchday.api.resource.DataSourceResource;
import net.tomasbot.matchday.api.resource.PlaintextDataSourceResource;
import net.tomasbot.matchday.api.resource.PlaintextDataSourceResource.PlaintextDataSourceModeller;
import net.tomasbot.matchday.api.service.DataSourceService;
import net.tomasbot.matchday.model.DataSource;
import net.tomasbot.matchday.model.PlaintextDataSource;
import net.tomasbot.matchday.model.SnapshotRequest;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/admin/data-sources")
public class DataSourceController {

  private final DataSourceService dataSourceService;
  private final DataSourceResourceAssembler dataSourceModeller;
  private final PlaintextDataSourceModeller plaintextDataSourceModeller;

  DataSourceController(
      DataSourceService dataSourceService,
      @Qualifier("baseDataSourceModeller") DataSourceResourceAssembler dataSourceModeller,
      PlaintextDataSourceModeller plaintextDataSourceModeller) {
    this.dataSourceService = dataSourceService;
    this.dataSourceModeller = dataSourceModeller;
    this.plaintextDataSourceModeller = plaintextDataSourceModeller;
  }

  @RequestMapping(
      value = {"", "/"},
      method = RequestMethod.GET,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<CollectionModel<DataSourceResource>> getAllDataSources() {
    final List<DataSource<?>> dataSources = dataSourceService.fetchAll();
    return ResponseEntity.ok(dataSourceModeller.toCollectionModel(dataSources));
  }

  @RequestMapping(
      value = "/data-source/{dataSourceId}",
      method = RequestMethod.GET,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<DataSourceResource> getDataSource(
      @PathVariable("dataSourceId") UUID dataSourceId) {
    return dataSourceService
        .fetchById(dataSourceId)
        .map(dataSourceModeller::toModel)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @RequestMapping(
      value = "/for-plugin/{pluginId}",
      method = RequestMethod.GET,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<CollectionModel<DataSourceResource>> getDataSourcesForPlugin(
      @PathVariable("pluginId") UUID pluginId) {
    List<DataSource<?>> dataSources = dataSourceService.getDataSourcesForPlugin(pluginId);

    List<DataSourceResource> resources =
        dataSources.stream()
            .map(dataSource -> {
              if (dataSource instanceof PlaintextDataSource<?> plainDataSource)
                return plaintextDataSourceModeller.toModel(plainDataSource);
              else return dataSourceModeller.toModel(dataSource);
            })
            .toList();
    CollectionModel<DataSourceResource> model = CollectionModel.of(resources);
    dataSourceModeller.addLinks(model);

    return ResponseEntity.ok(model);
  }

  @RequestMapping(
      value = "/refresh",
      method = RequestMethod.POST,
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<SnapshotRequest> refreshAllSources(
      @RequestBody SnapshotRequest snapshotRequest) throws IOException {
    SnapshotRequest status = dataSourceService.refreshAllDataSources(snapshotRequest);
    return ResponseEntity.ok().body(status);
  }

  @RequestMapping(
      value = "/refresh/on-url",
      method = RequestMethod.POST,
      consumes = MediaType.APPLICATION_JSON_VALUE)
  public void refreshOnUrl(@RequestBody @NotNull UrlRequest request) throws IOException {
    dataSourceService.refreshOnUrl(request.getUrl());
  }

  @RequestMapping(
      value = "/data-source",
      method = RequestMethod.POST,
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<PlaintextDataSourceResource> addPlaintextDataSource(
      @RequestBody PlaintextDataSourceResource resource) {
    DataSource<?> dataSource = plaintextDataSourceModeller.fromModel(resource);

    DataSource<?> source = dataSourceService.save(dataSource);
    PlaintextDataSourceResource model = plaintextDataSourceModeller.toModel(source);

    return ResponseEntity.ok(model);
  }

  @RequestMapping(
      value = "/data-source",
      method = RequestMethod.PATCH,
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<PlaintextDataSourceResource> updatePlaintextDataSource(
      @RequestBody PlaintextDataSourceResource resource) {
    DataSource<?> dataSource = plaintextDataSourceModeller.fromModel(resource);

    DataSource<?> updatedDataSource = dataSourceService.update(dataSource);
    PlaintextDataSourceResource model = plaintextDataSourceModeller.toModel(updatedDataSource);

    return ResponseEntity.ok(model);
  }

  @RequestMapping(value = "/data-source/{id}/status", method = RequestMethod.POST)
  public ResponseEntity<Boolean> toggleDataSourceEnabled(
      @PathVariable UUID id, @RequestParam boolean enabled) {
    boolean isEnabled = dataSourceService.toggleDataSourceEnabled(id, enabled);
    return ResponseEntity.ok(isEnabled);
  }

  @RequestMapping(value = "/data-source/{id}/use-flaresolverr", method = RequestMethod.POST)
  public ResponseEntity<Boolean> toggleDataSourceIsFlared(
      @PathVariable UUID id, @RequestParam boolean enabled) {
    boolean isFlared = dataSourceService.toggleIsDataSourceFlared(id, enabled);
    return ResponseEntity.ok(isFlared);
  }

  @RequestMapping(value = "/data-source/{dataSourceId}", method = RequestMethod.DELETE)
  public ResponseEntity<UUID> deleteDataSource(@PathVariable("dataSourceId") UUID dataSourceID) {
    dataSourceService.delete(dataSourceID);
    return ResponseEntity.ok(dataSourceID);
  }

  @Data
  public static class UrlRequest {
    private URL url;
  }
}

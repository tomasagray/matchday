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

package net.tomasbot.matchday.api.resource;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import com.fasterxml.jackson.annotation.JsonRootName;
import java.net.URI;
import java.util.UUID;
import lombok.*;
import net.tomasbot.matchday.api.controller.admin.DataSourceController;
import net.tomasbot.matchday.model.DataSource;
import net.tomasbot.matchday.model.DataSource.DataSourceImpl;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;
import org.springframework.stereotype.Component;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonRootName(value = "data_source")
@Relation(collectionRelation = "data_source")
public class DataSourceResource extends RepresentationModel<DataSourceResource> {

  private UUID dataSourceId;
  private Class<?> clazz;
  private String title;
  private URI baseUri;
  private UUID pluginId;
  private boolean enabled;
  private boolean isFlared;

  @Component("baseDataSourceModeller")
  public static class DataSourceResourceAssembler
      extends EntityModeller<DataSource<?>, DataSourceResource> {

    DataSourceResourceAssembler() {
      super(DataSourceController.class, DataSourceResource.class);
    }

    public void addLinks(@NonNull CollectionModel<DataSourceResource> resources) {
      for (DataSourceResource resource : resources) {
        resources.add(
            linkTo(
                    methodOn(DataSourceController.class)
                        .getDataSourcesForPlugin(resource.getPluginId()))
                .withSelfRel());
      }
    }

    @Override
    public @NotNull DataSourceResource toModel(@NotNull DataSource<?> entity) {

      DataSourceResource resource = instantiateModel(entity);
      resource.setDataSourceId(entity.getDataSourceId());
      resource.setClazz(entity.getClazz());
      resource.setTitle(entity.getTitle());
      resource.setBaseUri(entity.getBaseUri());
      resource.setPluginId(entity.getPluginId());
      resource.setEnabled(entity.isEnabled());
      resource.setFlared(entity.isFlared());
      resource.add(
          linkTo(methodOn(DataSourceController.class).getDataSource(entity.getDataSourceId()))
              .withSelfRel());

      return resource;
    }

    @Override
    public @NotNull CollectionModel<DataSourceResource> toCollectionModel(
        @NotNull Iterable<? extends DataSource<?>> entities) {
      CollectionModel<DataSourceResource> resources = super.toCollectionModel(entities);
      addLinks(resources);

      return resources;
    }

    @Override
    public DataSource<?> fromModel(@Nullable DataSourceResource model) {
      if (model == null) return null;

      DataSource<?> dataSource =
          new DataSourceImpl<>(model.getTitle(), model.getBaseUri(), model.getClazz());

      dataSource.setDataSourceId(model.getDataSourceId());
      dataSource.setPluginId(model.getPluginId());
      dataSource.setEnabled(model.isEnabled());
      dataSource.setFlared(model.isFlared());

      return dataSource;
    }
  }
}

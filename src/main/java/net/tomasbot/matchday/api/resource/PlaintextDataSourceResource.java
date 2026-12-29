package net.tomasbot.matchday.api.resource;

import com.fasterxml.jackson.annotation.JsonRootName;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.tomasbot.matchday.model.DataSource;
import net.tomasbot.matchday.model.PatternKit;
import net.tomasbot.matchday.model.PlaintextDataSource;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;
import org.springframework.hateoas.server.core.Relation;
import org.springframework.stereotype.Component;

@Getter
@Setter
@NoArgsConstructor
@JsonRootName(value = "data_source")
@Relation(collectionRelation = "data_source")
public class PlaintextDataSourceResource extends DataSourceResource {

  private String linkSelector;
  private List<? extends PatternKit<?>> patternKits;

  PlaintextDataSourceResource(@NotNull DataSourceResource base) {
    this.setDataSourceId(base.getDataSourceId());
    this.setClazz(base.getClazz());
    this.setTitle(base.getTitle());
    this.setBaseUri(base.getBaseUri());
    this.setPluginId(base.getPluginId());
    this.setEnabled(base.isEnabled());
    this.setFlared(base.isFlared());
  }

  @Component
  public static class PlaintextDataSourceModeller extends DataSourceResourceAssembler {

    @Override
    public @NotNull PlaintextDataSourceResource toModel(@NotNull DataSource<?> entity) {
      if (entity instanceof final PlaintextDataSource<?> plaintextEntity) {
        DataSourceResource base = super.toModel(entity);
        PlaintextDataSourceResource plaintextResource = new PlaintextDataSourceResource(base);

        List<PatternKit<?>> patternKits = plaintextEntity.getPatternKits();
        String linkSelector = plaintextEntity.getLinkSelector();

        plaintextResource.setPatternKits(patternKits);
        plaintextResource.setLinkSelector(linkSelector);

        return plaintextResource;
      } else throw new IllegalArgumentException("Entity is not a PlaintextDataSource: " + entity);
    }

    @Override
    public PlaintextDataSource<?> fromModel(@Nullable DataSourceResource model) {
      if (model instanceof PlaintextDataSourceResource plaintextModel) {
        DataSource<?> source = super.fromModel(model);
        PlaintextDataSource<?> dataSource = PlaintextDataSource.from(source);

        dataSource.addAllPatternKits(plaintextModel.getPatternKits());
        dataSource.setLinkSelector(plaintextModel.getLinkSelector());

        return dataSource;
      } else throw new IllegalArgumentException("Not a PlaintextDataSourceResource: " + model);
    }
  }
}

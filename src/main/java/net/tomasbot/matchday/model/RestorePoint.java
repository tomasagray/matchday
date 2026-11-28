package net.tomasbot.matchday.model;

import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.util.Objects;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import net.tomasbot.matchday.db.converter.PathConverter;
import net.tomasbot.matchday.db.converter.TimestampConverter;
import org.hibernate.Hibernate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

@Entity
@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
public class RestorePoint {

  @Id
  @UuidGenerator
  @JdbcTypeCode(SqlTypes.VARCHAR)
  private UUID id;

  @Convert(converter = PathConverter.class)
  private Path backupArchive;

  @Convert(converter = TimestampConverter.class)
  private Timestamp timestamp;

  private Long filesize;
  private Integer eventCount;
  private Integer competitionCount;
  private Integer teamCount;
  private Integer dataSourceCount;
  private Integer fileServerUserCount;

  public RestorePoint() {}

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
    RestorePoint that = (RestorePoint) o;
    return getId() != null && Objects.equals(getId(), that.getId());
  }

  @Override
  public int hashCode() {
    return getClass().hashCode();
  }
}

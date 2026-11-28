package net.tomasbot.matchday.model;

import jakarta.persistence.*;
import java.sql.Timestamp;
import java.util.UUID;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Builder
@Entity
@AllArgsConstructor
public class SanityReport {

  @Id
  @UuidGenerator
  @JdbcTypeCode(SqlTypes.VARCHAR)
  private UUID id;

  @OneToOne(cascade = CascadeType.ALL)
  private ArtworkSanityReport artworkSanityReport;

  @OneToOne(cascade = CascadeType.ALL)
  private VideoSanityReport videoSanityReport;

  private Timestamp timestamp;
  private boolean requiresHealing;
}

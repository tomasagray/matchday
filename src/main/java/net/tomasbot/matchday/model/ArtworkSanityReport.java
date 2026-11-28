package net.tomasbot.matchday.model;

import jakarta.persistence.*;
import java.util.List;
import java.util.UUID;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;
import org.jetbrains.annotations.NotNull;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Builder
@Entity
@AllArgsConstructor
public class ArtworkSanityReport {

  @Id
  @UuidGenerator
  @JdbcTypeCode(SqlTypes.VARCHAR)
  private UUID id;

  @ElementCollection @ToString.Exclude private List<String> danglingFiles;

  @OneToMany(cascade = CascadeType.ALL)
  @ToString.Exclude
  private List<DanglingArtwork> danglingDbEntries;

  private long totalFiles;
  private long totalDbEntries;

  @Entity
  @Getter
  @Setter
  @NoArgsConstructor
  public static class DanglingArtwork {

    @Id
    @UuidGenerator
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UUID id;

    private Long artworkId;
    private Long filesize;
    private int height;
    private int width;
    private String filePath;
    private String createDate;

    public DanglingArtwork(@NotNull Artwork artwork) {
      this.artworkId = artwork.getId();
      this.filesize = artwork.getFileSize();
      this.height = artwork.getHeight();
      this.width = artwork.getWidth();
      this.filePath = artwork.getFile().toString();
      this.createDate = artwork.getCreated().toString();
    }
  }
}

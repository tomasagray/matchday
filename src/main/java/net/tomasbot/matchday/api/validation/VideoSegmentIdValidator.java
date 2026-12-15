package net.tomasbot.matchday.api.validation;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

@Component
public class VideoSegmentIdValidator {

  private static final String ERR_PREFIX = "Invalid video segment ID: ";
  private static final int SAFETY_LIMIT = 100;

  // for pattern validation
  private static final int MIN_ID_LEN = 1;
  private static final int MAX_ID_LEN = 8;
  private static final Pattern SEGEMENT_PATTERN;

  // initialize segment ID matcher pattern
  static {
    String regex = String.format("^segment_\\d{%d,%d}.ts$", MIN_ID_LEN, MAX_ID_LEN);
    SEGEMENT_PATTERN = Pattern.compile(regex);
  }

  @Contract(pure = true)
  private static @NonNull String getErrorMsg(@Nullable String segmentId) {
    if (segmentId == null) return ERR_PREFIX + "null";
    else {
      String msg =
          segmentId.length() > SAFETY_LIMIT ? segmentId.substring(0, SAFETY_LIMIT) : segmentId;
      return ERR_PREFIX + msg;
    }
  }

  /**
   * Ensure the supplied video segment ID is legal
   *
   * @param segmentId Unsanitized video segment ID
   * @return Sanitized and validated video segment ID
   */
  public String validateSegmentId(@Nullable String segmentId) {
    // ensure segment is not blank
    if (segmentId == null || segmentId.isBlank())
      throw new IllegalArgumentException(getErrorMsg(segmentId));

    if (segmentId.length() > SAFETY_LIMIT)
      throw new IllegalArgumentException("Video segment ID too long");

    // match segment ID to pattern; if it passes, return the sanitized (matched) ID
    Matcher matcher = SEGEMENT_PATTERN.matcher(segmentId);
    if (matcher.find()) return matcher.group();
    else throw new IllegalArgumentException(getErrorMsg(segmentId));
  }
}

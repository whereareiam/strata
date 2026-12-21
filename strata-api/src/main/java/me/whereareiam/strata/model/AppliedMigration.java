package me.whereareiam.strata.model;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;

/**
 * A migration an installation has behind it.
 */
@Value
public class AppliedMigration {
	/** Name of the entry recorded for a version a baseline found. */
	public static final String BASELINE = "baseline";

	/** Name of the entry recorded for a new installation built by the stream's creation action. */
	public static final String CREATION = "creation";

	/** Version the stream reached with this entry. */
	int version;

	/**
	 * Name the migration had when it was applied; {@link #BASELINE} for a version a baseline found,
	 * {@link #CREATION} for a new installation built by the stream's creation action.
	 */
	@NotNull String name;

	/** When the entry was recorded, to the millisecond. */
	@NotNull Instant appliedAt;
}

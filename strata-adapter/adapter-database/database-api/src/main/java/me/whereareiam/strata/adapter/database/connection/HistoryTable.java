package me.whereareiam.strata.adapter.database.connection;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The table in which a database remembers the migrations applied to it, one row per stream and
 * version: its name, its columns and the statements that create it and record a row. The highest
 * row of a stream is the version the stream has reached; names and times are kept for people.
 * <p>
 * Its SQL is the same on every supported database, so a script for any of them writes it as it is.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HistoryTable {
	/** Name of the table. */
	public static final String NAME = "strata_history";

	/** Its columns, in the order {@link #INSERT} and {@link #insert(List)} take their values. */
	public static final List<String> COLUMNS = List.of("stream", "version", "name", "applied_at");

	/** Creates the table unless it exists. */
	public static final String CREATE = "CREATE TABLE IF NOT EXISTS " + NAME + " ("
			+ "stream VARCHAR(100) NOT NULL, "
			+ "version INT NOT NULL, "
			+ "name VARCHAR(100) NOT NULL, "
			+ "applied_at BIGINT NOT NULL, "
			+ "PRIMARY KEY (stream, version))";

	/**
	 * Records a row, parameterized by the stream, the version, the entry's name and when it was
	 * applied in epoch milliseconds.
	 */
	public static final String INSERT = insert(List.of("?", "?", "?", "?"));

	/**
	 * Writes the statement that records a row whose values are written down as literals.
	 *
	 * @param values the stream, the version, the entry's name and when it was applied in epoch
	 *               milliseconds, each as a literal
	 * @return the statement
	 */
	public static @NotNull String insert(@NotNull List<String> values) {
		if (values.size() != COLUMNS.size())
			throw new IllegalArgumentException("A history row has " + COLUMNS.size() + " values, not " + values.size());

		return "INSERT INTO " + NAME + " (" + String.join(", ", COLUMNS) + ") VALUES (" + String.join(", ", values) + ")";
	}
}

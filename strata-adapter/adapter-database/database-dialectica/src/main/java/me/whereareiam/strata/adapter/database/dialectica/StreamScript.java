package me.whereareiam.strata.adapter.database.dialectica;

import me.whereareiam.dialectica.Dialect;
import me.whereareiam.dialectica.Dialectica;
import me.whereareiam.dialectica.ScriptRenderer;
import me.whereareiam.dialectica.schema.Schema;
import me.whereareiam.dialectica.schema.type.ColumnType;
import me.whereareiam.strata.adapter.database.connection.HistoryTable;
import me.whereareiam.strata.migration.Migration;
import me.whereareiam.strata.model.AppliedMigration;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Writes the new installation of a stream down as a script of one database: what Strata does on an
 * empty database when the stream's creation is a {@link SchemaCreation}, as statements to run by
 * hand or by another tool. After the script, the database stands where Strata would have left it:
 * the schema's tables exist, and the history records the stream at its latest version with a
 * {@link AppliedMigration#CREATION creation} entry, so Strata applies nothing on its next run.
 * <pre>{@code
 * StreamScript script = StreamScript.of(Dialect.named("MySQL"));
 * List<String> statements = script.creation("plugin/accounts", schema, migrations, Instant.now());
 * }</pre>
 * The history table is created unless it exists, so scripts of several streams can run on one
 * database; each stream's tables must not exist yet.
 */
public final class StreamScript {
	private final ScriptRenderer script;

	private StreamScript(ScriptRenderer script) {
		this.script = script;
	}

	/**
	 * Returns the script writer of a dialect.
	 *
	 * @param dialect dialect to write, such as {@code Dialect.named("PostgreSQL")}
	 * @return the writer
	 */
	public static @NotNull StreamScript of(@NotNull Dialect dialect) {
		return new StreamScript(Dialectica.script(Objects.requireNonNull(dialect, "dialect")));
	}

	/**
	 * Writes a stream's new installation: its schema's tables, the history table and the history's
	 * creation entry at the stream's latest version.
	 *
	 * @param stream     the stream's id
	 * @param schema     the schema its {@link SchemaCreation} creates
	 * @param migrations the stream's migrations, which give its latest version
	 * @param appliedAt  when the entry says the installation was made, kept to the millisecond
	 * @return the statements, in order
	 */
	public @NotNull List<String> creation(
			@NotNull String stream,
			@NotNull Schema schema,
			@NotNull Collection<? extends Migration<?>> migrations,
			@NotNull Instant appliedAt
	) {
		Dialect dialect = script.dialect();
		List<String> entry = List.of(
				dialect.literal(ColumnType.varchar(100), Objects.requireNonNull(stream, "stream")),
				dialect.literal(ColumnType.integer(), Migration.latestVersion(migrations)),
				dialect.literal(ColumnType.varchar(100), AppliedMigration.CREATION),
				dialect.literal(ColumnType.bigint(), appliedAt.truncatedTo(ChronoUnit.MILLIS).toEpochMilli())
		);

		List<String> statements = new ArrayList<>(script.create(schema));
		statements.add(HistoryTable.CREATE);
		statements.add(HistoryTable.insert(entry));

		return statements;
	}
}

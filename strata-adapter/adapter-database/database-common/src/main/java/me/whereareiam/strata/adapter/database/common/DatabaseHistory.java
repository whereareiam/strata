package me.whereareiam.strata.adapter.database.common;

import lombok.RequiredArgsConstructor;
import me.whereareiam.strata.adapter.database.connection.DatabaseContext;
import me.whereareiam.strata.adapter.database.connection.HistoryTable;
import me.whereareiam.strata.model.AppliedMigration;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.OptionalInt;

/**
 * Reads and writes a database's {@link HistoryTable}.
 */
@RequiredArgsConstructor
final class DatabaseHistory {
	private static final String SELECT = "SELECT MAX(version) FROM " + HistoryTable.NAME + " WHERE stream = ?";

	private final DatabaseContext context;
	private boolean tableKnown;

	OptionalInt version(String stream) throws SQLException {
		if (!tableKnown && !context.tableExists(HistoryTable.NAME)) return OptionalInt.empty();

		try (PreparedStatement statement = context.getConnection().prepareStatement(SELECT)) {
			statement.setString(1, stream);
			try (ResultSet rows = statement.executeQuery()) {
				if (!rows.next()) return OptionalInt.empty();

				int version = rows.getInt(1);
				return rows.wasNull() ? OptionalInt.empty() : OptionalInt.of(version);
			}
		}
	}

	/**
	 * Creates the table outside any migration's transaction: on databases that commit on every DDL
	 * statement, creating it later would commit a migration's data changes ahead of its entry.
	 */
	void createTable() throws SQLException {
		if (tableKnown) return;

		context.execute(HistoryTable.CREATE);
		tableKnown = true;
	}

	void record(String stream, AppliedMigration entry) throws SQLException {
		context.update(HistoryTable.INSERT, stream, entry.getVersion(), entry.getName(), entry.getAppliedAt().toEpochMilli());
	}
}

package net.softwareengineering.lms_back.config;

import java.sql.SQLException;

import com.zaxxer.hikari.SQLExceptionOverride;

// D-18 (KAN-73), AD-07: a pooled connection that got SQLITE_BUSY is removed from the pool.
// The SQLite driver marks a connection as "in a transaction" before it runs BEGIN IMMEDIATE.
// When BEGIN fails with SQLITE_BUSY the mark stays, so the next request on that connection
// sends no BEGIN: its statements are stored at once, without the lock, and its commit fails.
// Hikari asks this class about every SQLException of a pooled connection
// (spring.datasource.hikari.exception-override-class-name); MUST_EVICT closes the connection
// when it is given back, and the pool opens a new, correct one.
public class SqliteBusyConnectionEviction implements SQLExceptionOverride {

    // SQLite result code SQLITE_BUSY. Its extended codes (SQLITE_BUSY_RECOVERY, _SNAPSHOT,
    // _TIMEOUT) share it in the low byte. The driver passes the code as the vendor error code;
    // the driver classes are not used here, because the driver is a runtime dependency only.
    private static final int SQLITE_BUSY = 5;

    @java.lang.Override
    public SQLExceptionOverride.Override adjudicate(SQLException exception) {
        if ((exception.getErrorCode() & 0xFF) == SQLITE_BUSY) {
            return SQLExceptionOverride.Override.MUST_EVICT;
        }
        return SQLExceptionOverride.Override.CONTINUE_EVICT;
    }
}

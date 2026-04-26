package com.example.nursestimer.db;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.nursestimer.model.TimerTemplate;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SuppressWarnings({"unchecked", "deprecation"})
public final class TimerTemplateDao_Impl implements TimerTemplateDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TimerTemplate> __insertionAdapterOfTimerTemplate;

  private final EntityDeletionOrUpdateAdapter<TimerTemplate> __deletionAdapterOfTimerTemplate;

  private final EntityDeletionOrUpdateAdapter<TimerTemplate> __updateAdapterOfTimerTemplate;

  public TimerTemplateDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTimerTemplate = new EntityInsertionAdapter<TimerTemplate>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `timer_templates` (`id`,`testName`,`durationInMinutes`) VALUES (nullif(?, 0),?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final TimerTemplate entity) {
        statement.bindLong(1, entity.id);
        if (entity.testName == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.testName);
        }
        statement.bindLong(3, entity.durationInMinutes);
      }
    };
    this.__deletionAdapterOfTimerTemplate = new EntityDeletionOrUpdateAdapter<TimerTemplate>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `timer_templates` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final TimerTemplate entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfTimerTemplate = new EntityDeletionOrUpdateAdapter<TimerTemplate>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `timer_templates` SET `id` = ?,`testName` = ?,`durationInMinutes` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final TimerTemplate entity) {
        statement.bindLong(1, entity.id);
        if (entity.testName == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.testName);
        }
        statement.bindLong(3, entity.durationInMinutes);
        statement.bindLong(4, entity.id);
      }
    };
  }

  @Override
  public void insert(final TimerTemplate timerTemplate) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfTimerTemplate.insert(timerTemplate);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final TimerTemplate timerTemplate) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfTimerTemplate.handle(timerTemplate);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final TimerTemplate timerTemplate) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfTimerTemplate.handle(timerTemplate);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public List<TimerTemplate> getAll() {
    final String _sql = "SELECT * FROM timer_templates";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTestName = CursorUtil.getColumnIndexOrThrow(_cursor, "testName");
      final int _cursorIndexOfDurationInMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "durationInMinutes");
      final List<TimerTemplate> _result = new ArrayList<TimerTemplate>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final TimerTemplate _item;
        final String _tmpTestName;
        if (_cursor.isNull(_cursorIndexOfTestName)) {
          _tmpTestName = null;
        } else {
          _tmpTestName = _cursor.getString(_cursorIndexOfTestName);
        }
        final int _tmpDurationInMinutes;
        _tmpDurationInMinutes = _cursor.getInt(_cursorIndexOfDurationInMinutes);
        _item = new TimerTemplate(_tmpTestName,_tmpDurationInMinutes);
        _item.id = _cursor.getInt(_cursorIndexOfId);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}

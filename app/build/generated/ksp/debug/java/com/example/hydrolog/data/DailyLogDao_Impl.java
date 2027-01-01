package com.example.hydrolog.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class DailyLogDao_Impl implements DailyLogDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<DailyLogEntity> __insertionAdapterOfDailyLogEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public DailyLogDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDailyLogEntity = new EntityInsertionAdapter<DailyLogEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `daily_logs` (`dateKey`,`water`,`vitD`,`magnez`) VALUES (?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DailyLogEntity entity) {
        statement.bindString(1, entity.getDateKey());
        statement.bindLong(2, entity.getWater());
        final int _tmp = entity.getVitD() ? 1 : 0;
        statement.bindLong(3, _tmp);
        final int _tmp_1 = entity.getMagnez() ? 1 : 0;
        statement.bindLong(4, _tmp_1);
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM daily_logs";
        return _query;
      }
    };
  }

  @Override
  public Object insertOrUpdate(final DailyLogEntity entity,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfDailyLogEntity.insert(entity);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<DailyLogEntity> entities,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfDailyLogEntity.insert(entities);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<DailyLogEntity>> getAllLogsFlow() {
    final String _sql = "SELECT * FROM daily_logs";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_logs"}, new Callable<List<DailyLogEntity>>() {
      @Override
      @NonNull
      public List<DailyLogEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDateKey = CursorUtil.getColumnIndexOrThrow(_cursor, "dateKey");
          final int _cursorIndexOfWater = CursorUtil.getColumnIndexOrThrow(_cursor, "water");
          final int _cursorIndexOfVitD = CursorUtil.getColumnIndexOrThrow(_cursor, "vitD");
          final int _cursorIndexOfMagnez = CursorUtil.getColumnIndexOrThrow(_cursor, "magnez");
          final List<DailyLogEntity> _result = new ArrayList<DailyLogEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DailyLogEntity _item;
            final String _tmpDateKey;
            _tmpDateKey = _cursor.getString(_cursorIndexOfDateKey);
            final int _tmpWater;
            _tmpWater = _cursor.getInt(_cursorIndexOfWater);
            final boolean _tmpVitD;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfVitD);
            _tmpVitD = _tmp != 0;
            final boolean _tmpMagnez;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfMagnez);
            _tmpMagnez = _tmp_1 != 0;
            _item = new DailyLogEntity(_tmpDateKey,_tmpWater,_tmpVitD,_tmpMagnez);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllLogs(final Continuation<? super List<DailyLogEntity>> $completion) {
    final String _sql = "SELECT * FROM daily_logs";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DailyLogEntity>>() {
      @Override
      @NonNull
      public List<DailyLogEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDateKey = CursorUtil.getColumnIndexOrThrow(_cursor, "dateKey");
          final int _cursorIndexOfWater = CursorUtil.getColumnIndexOrThrow(_cursor, "water");
          final int _cursorIndexOfVitD = CursorUtil.getColumnIndexOrThrow(_cursor, "vitD");
          final int _cursorIndexOfMagnez = CursorUtil.getColumnIndexOrThrow(_cursor, "magnez");
          final List<DailyLogEntity> _result = new ArrayList<DailyLogEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DailyLogEntity _item;
            final String _tmpDateKey;
            _tmpDateKey = _cursor.getString(_cursorIndexOfDateKey);
            final int _tmpWater;
            _tmpWater = _cursor.getInt(_cursorIndexOfWater);
            final boolean _tmpVitD;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfVitD);
            _tmpVitD = _tmp != 0;
            final boolean _tmpMagnez;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfMagnez);
            _tmpMagnez = _tmp_1 != 0;
            _item = new DailyLogEntity(_tmpDateKey,_tmpWater,_tmpVitD,_tmpMagnez);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getLogByDate(final String dateKey,
      final Continuation<? super DailyLogEntity> $completion) {
    final String _sql = "SELECT * FROM daily_logs WHERE dateKey = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, dateKey);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<DailyLogEntity>() {
      @Override
      @Nullable
      public DailyLogEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDateKey = CursorUtil.getColumnIndexOrThrow(_cursor, "dateKey");
          final int _cursorIndexOfWater = CursorUtil.getColumnIndexOrThrow(_cursor, "water");
          final int _cursorIndexOfVitD = CursorUtil.getColumnIndexOrThrow(_cursor, "vitD");
          final int _cursorIndexOfMagnez = CursorUtil.getColumnIndexOrThrow(_cursor, "magnez");
          final DailyLogEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpDateKey;
            _tmpDateKey = _cursor.getString(_cursorIndexOfDateKey);
            final int _tmpWater;
            _tmpWater = _cursor.getInt(_cursorIndexOfWater);
            final boolean _tmpVitD;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfVitD);
            _tmpVitD = _tmp != 0;
            final boolean _tmpMagnez;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfMagnez);
            _tmpMagnez = _tmp_1 != 0;
            _result = new DailyLogEntity(_tmpDateKey,_tmpWater,_tmpVitD,_tmpMagnez);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<DailyLogEntity> getLogByDateFlow(final String dateKey) {
    final String _sql = "SELECT * FROM daily_logs WHERE dateKey = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, dateKey);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_logs"}, new Callable<DailyLogEntity>() {
      @Override
      @Nullable
      public DailyLogEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDateKey = CursorUtil.getColumnIndexOrThrow(_cursor, "dateKey");
          final int _cursorIndexOfWater = CursorUtil.getColumnIndexOrThrow(_cursor, "water");
          final int _cursorIndexOfVitD = CursorUtil.getColumnIndexOrThrow(_cursor, "vitD");
          final int _cursorIndexOfMagnez = CursorUtil.getColumnIndexOrThrow(_cursor, "magnez");
          final DailyLogEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpDateKey;
            _tmpDateKey = _cursor.getString(_cursorIndexOfDateKey);
            final int _tmpWater;
            _tmpWater = _cursor.getInt(_cursorIndexOfWater);
            final boolean _tmpVitD;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfVitD);
            _tmpVitD = _tmp != 0;
            final boolean _tmpMagnez;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfMagnez);
            _tmpMagnez = _tmp_1 != 0;
            _result = new DailyLogEntity(_tmpDateKey,_tmpWater,_tmpVitD,_tmpMagnez);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}

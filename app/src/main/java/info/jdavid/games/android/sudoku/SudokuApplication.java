package info.jdavid.games.android.sudoku;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import info.jdavid.games.android.ProgressListener;
import info.jdavid.games.sudoku.DifficultyLevel;
import info.jdavid.games.sudoku.StreamLoader;
import info.jdavid.games.sudoku.SudokuGenerator;
import info.jdavid.games.sudoku.SudokuModel;
import info.jdavid.games.sudoku.SudokuModelImpl;
import info.jdavid.games.sudoku.SudokuModelString;
import info.jdavid.games.sudoku.SudokuSolver;

public class SudokuApplication extends Application {

  private static final String MODEL_KEY = "SudokuModel";

  private SudokuModel _sudokuModel = new SudokuModelImpl();
  private SudokuGenerator _generator = new SudokuGenerator();

  private Lock _dbLock = new ReentrantLock();
  private SavedStateDatabaseHelper _dbHelper = null;

  private Collection<WeakReference<ProgressListener>> _progressListeners =
    new LinkedList<WeakReference<ProgressListener>>();

  private Collection<WeakReference<MenuListener>> _menuListeners =
    new LinkedList<WeakReference<MenuListener>>();

  private Lock _progressLock = new ReentrantLock();
  private boolean _generating = false;
  private boolean _restoring = false;

  private boolean _showErrorsOnHeader = false;
  private boolean _showErrorsBeforeHighlightOnHeader = true;
  private boolean _showBasicMethodsOnHeader = true;
  private boolean _lockOrientation = false;

  private int _clock = 0;

  private boolean _compressModel = true;

  @Override
  public void onTerminate() {
    _dbLock.lock();
    try {
      if (_dbHelper != null) {
        try {
          _dbHelper.close();
          _dbHelper = null;
        }
        catch (Exception ignored) {
        }
      }
    }
    finally {
      _dbLock.unlock();
    }
    super.onTerminate();
  }

  public boolean showErrorsOnHeader() {
    if (_sudokuModel != null && _sudokuModel.getNumberOfEmptyCells() == 0) {
      return true;
    }
    return _showErrorsOnHeader;
  }

  public boolean showErrorsBeforeHighlightOnHeader() {
    return _showErrorsBeforeHighlightOnHeader;
  }

  public boolean showBasicMethodsOnHeader() {
    return _showBasicMethodsOnHeader;
  }

  public void setShowErrorsOnHeader(boolean show) {
    _showErrorsOnHeader = show;
  }

  public void setShowErrorsBeforeHighlightOnHeader(boolean show) {
    _showErrorsBeforeHighlightOnHeader = show;
  }

  public void setShowBasicMethodsOnHeader(boolean show) {
    _showBasicMethodsOnHeader = show;
  }

  public boolean lockOrientation() {
    return _lockOrientation;
  }

  public void setLockOrientation(boolean lock) {
    _lockOrientation = lock;
  }

  public int clock() {
    return _clock;
  }

  public void setClock(int clock) {
    _clock = clock;
  }

  public SudokuModel getSudokuModel() {
    return _sudokuModel;
  }

  public SudokuModel generateNewSudokuModel(DifficultyLevel difficultyLevel) {
    boolean generate = false;
    _progressLock.lock();
    try {
      if (!isInProgress()) {
        _generating = true;
        for (ProgressListener listener: getProgressListeners()) {
          listener.progressStarted(DialogID.PROGRESS_GENERATING.ordinal());
        }
        generate = true;
      }
    }
    finally {
      _progressLock.unlock();
    }
    if (generate) {
      try {
        return new SudokuModelImpl(difficultyLevel, _generator.generate(difficultyLevel));
      }
      finally {
        _progressLock.lock();
        try {
          _generating = false;
          for (ProgressListener listener: getProgressListeners()) {
            listener.progressEnded(DialogID.PROGRESS_GENERATING.ordinal());
          }
        }
        finally {
          _progressLock.unlock();
        }
      }
    }
    return null;
  }

  public SudokuModel getNewSudokuModel(DifficultyLevel difficultyLevel) {
    boolean generate = false;
    _progressLock.lock();
    try {
      if (!isInProgress()) {
        _generating = true;
        for (ProgressListener listener: getProgressListeners()) {
          listener.progressStarted(DialogID.PROGRESS_GENERATING.ordinal());
        }
        generate = true;
      }
    }
    finally {
      _progressLock.unlock();
    }
    if (generate) {
      try {
        if (difficultyLevel == null) {
          difficultyLevel = DifficultyLevel.CASUAL;
        }
        int index = nextIndex(difficultyLevel);
        InputStream stream = getResources().getAssets().open(difficultyLevel.toString(),
                                                             AssetManager.ACCESS_BUFFER);
        StreamLoader loader = new StreamLoader();
        try {
          loader.load(stream, index);
        }
        catch (Exception e) {
          return null;
        }
        finally {
          stream.close();
        }
        SudokuSolver solver = new SudokuSolver(SudokuGenerator.shuffle(loader.getSudoku()));
        return new SudokuModelImpl(difficultyLevel, solver.getRandomSolutionResult());
      }
      catch (IOException e) {
        throw new RuntimeException(e);
      }
      finally {
        _progressLock.lock();
        try {
          _generating = false;
          for (ProgressListener listener: getProgressListeners()) {
            listener.progressEnded(DialogID.PROGRESS_GENERATING.ordinal());
          }
        }
        finally {
          _progressLock.unlock();
        }
      }
    }
    return null;
  }

  public boolean isInProgress() {
    _progressLock.lock();
    try {
      return _generating || _restoring;
    }
    finally {
      _progressLock.unlock();
    }
  }

  private boolean isGenerating() {
    _progressLock.lock();
    try {
      return _generating;
    }
    finally {
      _progressLock.unlock();
    }
  }

  private boolean isRestoring() {
    _progressLock.lock();
    try {
      return _restoring;
    }
    finally {
      _progressLock.unlock();
    }
  }

  public void menuClicked(String tag) {
    for (MenuListener listener: getMenuListeners()) {
      listener.menuClicked(tag);
    }
  }

  public void menuLongClicked(String tag) {
    for (MenuListener listener: getMenuListeners()) {
      listener.menuLongClicked(tag);
    }
  }

  public void setSudokuModel(final SudokuModel model) {
    Collection<SudokuModel.Listener> collection = _sudokuModel.getListeners();
    final SudokuModel.Listener[] listeners =
      collection.toArray(new SudokuModel.Listener[collection.size()]);
    _sudokuModel = model;
    _sudokuModel.clearListeners();
    for (SudokuModel.Listener listener: listeners) {
      model.addListener(listener);
    }
  }

  private int nextIndex(DifficultyLevel level) {
    _dbLock.lock();
    try {
      if (_dbHelper == null) {
        try {
          _dbHelper = new SavedStateDatabaseHelper(this);
        }
        catch (PackageManager.NameNotFoundException e) {
          throw new RuntimeException(e);
        }
      }
      SQLiteDatabase db = _dbHelper.getWritableDatabase();
      String countQuery = SavedStateDatabaseHelper.COUNT_INDEX_QUERY_PREFIX + level.toString();
      Cursor cursor = db.rawQuery(countQuery , null);
      if (cursor == null || !cursor.moveToFirst() || cursor.getInt(0) == 0) {
        try {
          cursor.close();
        }
        catch (Exception ignored) {}
        ContentValues content = new ContentValues();
        Integer value = 0;
        content.put(SavedStateDatabaseHelper.INDEX_KEY, value);
        db.insert(SavedStateDatabaseHelper.INDEX_TABLE_NAME_PREFIX + level.toString(), null, content);
        return value;
      }
      else {
        try {
          cursor.close();
        }
        catch (Exception ignored) {}
        String query = SavedStateDatabaseHelper.GET_INDEX_QUERY_PREFIX + level.toString() +
                       SavedStateDatabaseHelper.GET_INDEX_QUERY_SUFFIX;
        cursor = db.rawQuery(query, null);
        Integer value = -1;
        if (cursor != null) {
          if (cursor.moveToFirst()) {
            value = cursor.getInt(0);
          }
          try {
            cursor.close();
          }
          catch (Exception ignored) {}
        }
        ++value;
        int count = getCount(level);
        if (value >= count) {
          value -= count;
        }
        ContentValues content = new ContentValues();
        content.put(SavedStateDatabaseHelper.INDEX_KEY, value);
        db.update(SavedStateDatabaseHelper.INDEX_TABLE_NAME_PREFIX + level.toString(),
                  content, null, null);
        return value;
      }
    }
    finally {
      _dbLock.unlock();
    }
  }

  private int getCount(DifficultyLevel level) {
    switch (level) { // 13500 total
      case CASUAL: return 5000;
      case NORMAL: return 2500;
      case INTERMEDIATE: return 2500;
      case ADVANCED: return 1750;
      case EXPERT: return 1250;
      case CHALLENGE: return 500;
      default: throw new IllegalArgumentException();
    }
  }

  synchronized void save() {
    if (_sudokuModel != null && _sudokuModel.getDifficulty() > 0) {
      boolean compressed = _compressModel;
      byte[] bytes = modelToBytes(_sudokuModel, compressed);
      _dbLock.lock();
      try {
        if (_dbHelper == null) {
          try {
            _dbHelper = new SavedStateDatabaseHelper(this);
          }
          catch (PackageManager.NameNotFoundException e) {
            throw new RuntimeException(e);
          }
        }
        SQLiteDatabase db = _dbHelper.getWritableDatabase();
        ContentValues content = new ContentValues();
        content.put(SavedStateDatabaseHelper.SCHEME_KEY,
                    ColorScheme.getCurrentColorScheme().ordinal());
        Cursor cursor = db.rawQuery(SavedStateDatabaseHelper.COUNT_SCHEME_QUERY, null);
        if (cursor == null || !cursor.moveToFirst() || cursor.getInt(0) == 0) {
          try {
            cursor.close();
          }
          catch (Exception ignored) {}
          db.insert(SavedStateDatabaseHelper.SCHEME_TABLE_NAME, null, content);
        }
        else {
          try {
            cursor.close();
          }
          catch (Exception ignored) {}
          db.update(SavedStateDatabaseHelper.SCHEME_TABLE_NAME, content, null, null);
        }
        content = new ContentValues();
        content.put(SavedStateDatabaseHelper.MODEL_KEY, bytes);
        cursor = db.rawQuery(SavedStateDatabaseHelper.COUNT_MODEL_QUERY, null);
        if (cursor == null || !cursor.moveToFirst() || cursor.getInt(0) == 0) {
          try {
            cursor.close();
          }
          catch (Exception ignored) {}
          db.insert(SavedStateDatabaseHelper.MODEL_TABLE_NAME, null, content);
        }
        else {
          try {
            cursor.close();
          }
          catch (Exception ignored) {}
          db.update(SavedStateDatabaseHelper.MODEL_TABLE_NAME, content, null, null);
        }
        content = new ContentValues();
        int config = 0;
        if (_showErrorsBeforeHighlightOnHeader) {
          config += 1;
        }
        if (_showErrorsOnHeader) {
          config += 10;
        }
        if (_showBasicMethodsOnHeader) {
          config += 100;
        }
        if (_lockOrientation) {
          config += 1000;
        }
        content.put(SavedStateDatabaseHelper.CONFIG_KEY, config);
        cursor = db.rawQuery(SavedStateDatabaseHelper.COUNT_CONFIG_QUERY, null);
        if (cursor == null || !cursor.moveToFirst() || cursor.getInt(0) == 0) {
          try {
            cursor.close();
          }
          catch (Exception ignored) {}
          db.insert(SavedStateDatabaseHelper.CONFIG_TABLE_NAME, null, content);
        }
        else {
          try {
            cursor.close();
          }
          catch (Exception ignored) {}
          db.update(SavedStateDatabaseHelper.CONFIG_TABLE_NAME, content, null, null);
        }
        content = new ContentValues();
        content.put(SavedStateDatabaseHelper.CLOCK_KEY, _clock);
        cursor = db.rawQuery(SavedStateDatabaseHelper.COUNT_CLOCK_QUERY, null);
        if (cursor == null || !cursor.moveToFirst() || cursor.getInt(0) == 0) {
          try {
            cursor.close();
          }
          catch (Exception ignored) {}
          db.insert(SavedStateDatabaseHelper.CLOCK_TABLE_NAME, null, content);
        }
        else {
          try {
            cursor.close();
          }
          catch (Exception ignored) {}
          db.update(SavedStateDatabaseHelper.CLOCK_TABLE_NAME, content, null, null);
        }
        content = new ContentValues();
        content.put(SavedStateDatabaseHelper.SETTING_KEY,
                    SavedStateDatabaseHelper.SETTING_COMPRESSION);
        content.put(SavedStateDatabaseHelper.SETTING_VALUE_KEY,
                    Boolean.toString(compressed));
        cursor = db.rawQuery(SavedStateDatabaseHelper.COUNT_COMPRESSION_SETTING_QUERY, null);
        if (cursor == null || !cursor.moveToFirst() || cursor.getInt(0) == 0) {
          try {
            cursor.close();
          }
          catch (Exception ignored) {}
          db.insert(SavedStateDatabaseHelper.SETTINGS_TABLE_NAME, null, content);
        }
        else {
          try {
            cursor.close();
          }
          catch (Exception ignored) {}
          db.update(SavedStateDatabaseHelper.SETTINGS_TABLE_NAME, content, null, null);
        }
      }
      finally {
        _dbLock.unlock();
      }
    }
  }

  synchronized SudokuModel restore() {
    boolean restore = false;
    _progressLock.lock();
    try {
      if (!isInProgress()) {
        _restoring = true;
        for (ProgressListener listener: getProgressListeners()) {
          listener.progressStarted(DialogID.PROGRESS_RESTORING.ordinal());
        }
        restore = true;
      }
    }
    finally {
      _progressLock.unlock();
    }
    if (restore) {
      try {
        _dbLock.lock();
        try {
          if (_dbHelper == null) {
            try {
              _dbHelper = new SavedStateDatabaseHelper(this);
            }
            catch (PackageManager.NameNotFoundException e) {
              throw new RuntimeException(e);
            }
          }
          SQLiteDatabase db = _dbHelper.getWritableDatabase();
          //Log.d("PERFORMANCE", "Got Database");
          int ord = -1;
          Cursor cursor = db.rawQuery(SavedStateDatabaseHelper.GET_SCHEME_QUERY, null);
          if (cursor != null) {
            if (cursor.moveToFirst()) {
              ord = cursor.getInt(0);
            }
            try {
              cursor.close();
            }
            catch (Exception ignored) {}
          }
          if (ord != -1) {
            ColorScheme.setColorScheme(ColorScheme.getAllColorSchemes()[ord]);
          }
          int config = 101;
          cursor = db.rawQuery(SavedStateDatabaseHelper.GET_CONFIG_QUERY, null);
          if (cursor != null) {
            if (cursor.moveToFirst()) {
              config = cursor.getInt(0);
            }
            try {
              cursor.close();
            }
            catch (Exception ignored) {}
          }
          boolean compressed = true;
          cursor = db.rawQuery(SavedStateDatabaseHelper.GET_COMPRESSION_SETTING_QUERY, null);
          if (cursor != null) {
            if (cursor.moveToFirst()) {
              compressed = Boolean.valueOf(cursor.getString(0));
            }
            try {
              cursor.close();
            }
            catch (Exception ignored) {}
          }
          _showErrorsBeforeHighlightOnHeader = config % 10 == 1;
          _showErrorsOnHeader = config % 100 >= 10;
          _showBasicMethodsOnHeader = config % 1000 >= 100;
          _lockOrientation = config % 10000 >= 1000;
          int clock = 0;
          cursor = db.rawQuery(SavedStateDatabaseHelper.GET_CLOCK_QUERY, null);
          if (cursor != null) {
            if (cursor.moveToFirst()) {
              clock = cursor.getInt(0);
            }
            try {
              cursor.close();
            }
            catch (Exception ignored) {}
          }
          _clock = clock;
          byte[] bytes = null;
          cursor = db.rawQuery(SavedStateDatabaseHelper.GET_MODEL_QUERY, null);
          if (cursor != null) {
            if (cursor.moveToFirst()) {
              bytes = cursor.getBlob(0);
            }
            try {
              cursor.close();
            }
            catch (Exception ignored) {}
          }
          if (bytes != null) {
            Log.d("PERFORMANCE", "Got model bytes (" + bytes.length + "b)");
            return bytesToModel(bytes, compressed);
          }
        }
        finally {
          Log.d("PERFORMANCE", "Model built");
          _dbLock.unlock();
        }
      }
      finally {
        _progressLock.lock();
        try {
          _restoring = false;
          for (ProgressListener listener: getProgressListeners()) {
            listener.progressEnded(DialogID.PROGRESS_RESTORING.ordinal());
          }
        }
        finally {
          _progressLock.unlock();
        }
      }
    }
    return null;
  }

  synchronized void deleteDB() {
    _dbLock.lock();
    try {
      if (_dbHelper != null) {
        try {
          _dbHelper.close();
        }
        catch (Exception ignored) {}
        _dbHelper = null;
      }
      try {
        deleteDatabase(SavedStateDatabaseHelper.DATABASE_NAME);
      }
      catch (Exception ignored) {}
    }
    finally {
      _dbLock.unlock();
    }
  }

  private byte[] modelToBytes(SudokuModel model, boolean compress) {
    return modelToBytes(model, compress, 9);
  }

  private byte[] modelToBytes(SudokuModel model, boolean compress, int compressionLevel) {
    byte[] bytes = null;
    ByteArrayOutputStream byteStream = null;
    try {
      byteStream = new ByteArrayOutputStream();
      ZipOutputStream zipStream = null;
      try {
        ObjectOutputStream stream = null;
        try {
          if (compress) {
            zipStream = new ZipOutputStream(byteStream);
            zipStream.setLevel(compressionLevel);
            zipStream.putNextEntry(new ZipEntry(MODEL_KEY));
            stream = new ObjectOutputStream(zipStream);
          }
          else {
            stream = new ObjectOutputStream(byteStream);
          }
          stream.writeObject(model);
          stream.flush();
          if (compress) {
            zipStream.closeEntry();
            zipStream.finish();
          }
          byteStream.flush();
          bytes = byteStream.toByteArray();
        }
        finally {
          if (stream != null) {
            try {
              stream.close();
            }
            catch (Exception ignored) {}
          }
        }
      }
      finally {
        if (zipStream != null) {
          try {
            zipStream.close();
          }
          catch (Exception ignored) {}
        }
      }
    }
    catch (IOException e) {
      throw new RuntimeException(e);
    }
    finally {
      if (byteStream != null) {
        try {
          byteStream.close();
        }
        catch (Exception ignored) {}
      }
    }
    return bytes;
  }

  private SudokuModel bytesToModel(byte[] bytes, boolean compressed) {
    SudokuModel model = null;
    ByteArrayInputStream byteStream = null;
    try {
      byteStream = new ByteArrayInputStream(bytes);
      InputStream dataStream;
      ZipInputStream zipStream = null;
      try {
        if (compressed) {
          zipStream = new ZipInputStream(byteStream);
          /*ZipEntry entry =*/ zipStream.getNextEntry();
          dataStream = zipStream;
        }
        else {
          dataStream = byteStream;
        }
        ObjectInputStream stream = null;
        try {
          stream = new ObjectInputStream(dataStream);
          try {
            model = (SudokuModel)stream.readObject();
          }
          catch (Exception e) {
            Log.w(this.getClass().getName(), "Failed to deserialize state", e);
          }
        }
        finally {
          if (stream != null) {
            try {
              stream.close();
            }
            catch (Exception ignored) {}
          }
        }
      }
      finally {
        if (zipStream != null) {
          try {
            zipStream.close();
          }
          catch (Exception ignored) {}
        }
      }
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
    finally {
      if (byteStream != null) {
        try {
          byteStream.close();
        }
        catch (Exception ignored) {}
      }
    }
    return model;
  }

  public void addProgressListener(ProgressListener listener) {
    _progressListeners.add(new WeakReference<ProgressListener>(listener));
    _progressLock.lock();
    try {
      if (isGenerating()) {
        listener.progressStarted(DialogID.PROGRESS_GENERATING.ordinal());
      }
      else {
        listener.progressEnded(DialogID.PROGRESS_GENERATING.ordinal());
      }
      if (isRestoring()) {
        listener.progressStarted(DialogID.PROGRESS_RESTORING.ordinal());
      }
      else {
        listener.progressEnded(DialogID.PROGRESS_RESTORING.ordinal());
      }
    }
    finally {
      _progressLock.unlock();
    }
  }

  public void removeProgressListener(ProgressListener listener) {
    Iterator<WeakReference<ProgressListener>> i = _progressListeners.iterator();
    while (i.hasNext()) {
      WeakReference<ProgressListener> ref = i.next();
      ProgressListener cur = ref.get();
      if (cur == null || cur == listener) {
        i.remove();
      }
    }
  }

  private Collection<ProgressListener> getProgressListeners() {
    LinkedList<ProgressListener> listeners = new LinkedList<ProgressListener>();
    Iterator<WeakReference<ProgressListener>> i = _progressListeners.iterator();
    while (i.hasNext()) {
      WeakReference<ProgressListener> ref = i.next();
      ProgressListener cur = ref.get();
      if (cur == null) {
        i.remove();
      }
      else {
        listeners.add(cur);
      }
    }
    return listeners;
  }

  public void addMenuListener(MenuListener listener) {
    _menuListeners.add(new WeakReference<MenuListener>(listener));
  }

  public void removeMenuListener(MenuListener listener) {
    Iterator<WeakReference<MenuListener>> i = _menuListeners.iterator();
    while (i.hasNext()) {
      WeakReference<MenuListener> ref = i.next();
      MenuListener cur = ref.get();
      if (cur == null || cur == listener) {
        i.remove();
      }
    }
  }

  private Collection<MenuListener> getMenuListeners() {
    LinkedList<MenuListener> listeners = new LinkedList<MenuListener>();
    Iterator<WeakReference<MenuListener>> i = _menuListeners.iterator();
    while (i.hasNext()) {
      WeakReference<MenuListener> ref = i.next();
      MenuListener cur = ref.get();
      if (cur == null) {
        i.remove();
      }
      else {
        listeners.add(cur);
      }
    }
    return listeners;
  }

  public static interface MenuListener {

    public void menuClicked(String tag);

    public void menuLongClicked(String tag);

  }

  public boolean isFirstLaunchSinceUpgrade() {
    _dbLock.lock();
    try {
      if (_dbHelper == null) {
        try {
          _dbHelper = new SavedStateDatabaseHelper(this);
        }
        catch (PackageManager.NameNotFoundException e) {
          throw new RuntimeException(e);
        }
      }
      if (!_dbHelper._init) {
        SQLiteDatabase db = null;
        try {
           db = _dbHelper.getWritableDatabase();
        }
        catch (Exception e) {
          Log.w(this.getClass().getName(), "Failed to open database", e);
        }
        finally {
          if (db != null) {
            try {
              db.close();
            }
            catch (Exception ignored) {}
          }
        }
      }
      return _dbHelper._upgraded;
    }
    finally {
      _dbLock.unlock();
    }
  }

  private class SavedStateDatabaseHelper extends SQLiteOpenHelper {

    private static final String INDEX_TABLE_NAME_PREFIX = "SavedCurrentIndex_";

    public static final String DATABASE_NAME = "SavedSudokuModel";
    public static final String MODEL_TABLE_NAME = "SavedSudokuModel";
    public static final String SCHEME_TABLE_NAME = "SavedColorScheme";
    public static final String CONFIG_TABLE_NAME = "Configuration";
    public static final String CLOCK_TABLE_NAME = "Clock";
    public static final String SETTINGS_TABLE_NAME = "Settings";
    public static final String MODEL_KEY = "Model";
    public static final String SCHEME_KEY = "Scheme";
    public static final String CONFIG_KEY = "Config";
    public static final String CLOCK_KEY = "Clock";
    public static final String INDEX_KEY = "CurrentIndex";
    public static final String SETTING_KEY = "Setting";
    public static final String SETTING_VALUE_KEY = "Value";

    public static final String SETTING_COMPRESSION = "CompressedModel";

    public static final String COUNT_MODEL_QUERY =
      "SELECT Count(" + MODEL_KEY + ") FROM " + MODEL_TABLE_NAME;
    public static final String GET_MODEL_QUERY =
      "SELECT " + MODEL_KEY + " FROM " + MODEL_TABLE_NAME + " LIMIT 1";
    public static final String COUNT_SCHEME_QUERY =
      "SELECT Count(" + SCHEME_KEY + ") FROM " + SCHEME_TABLE_NAME;
    public static final String GET_SCHEME_QUERY =
      "SELECT " + SCHEME_KEY + " FROM " + SCHEME_TABLE_NAME + " LIMIT 1";
    public static final String COUNT_CONFIG_QUERY =
      "SELECT Count(" + CONFIG_KEY + ") FROM " + CONFIG_TABLE_NAME;
    public static final String GET_CONFIG_QUERY =
      "SELECT " + CONFIG_KEY + " FROM " + CONFIG_TABLE_NAME + " LIMIT 1";
    public static final String COUNT_CLOCK_QUERY =
      "SELECT Count(" + CLOCK_KEY + ") FROM " + CLOCK_TABLE_NAME;
    public static final String GET_CLOCK_QUERY =
      "SELECT " + CLOCK_KEY + " FROM " + CLOCK_TABLE_NAME + " LIMIT 1";
    public static final String COUNT_INDEX_QUERY_PREFIX =
      "SELECT Count(" + INDEX_KEY + ") FROM " + INDEX_TABLE_NAME_PREFIX;
    public static final String GET_INDEX_QUERY_PREFIX =
      "SELECT " + INDEX_KEY + " FROM " + INDEX_TABLE_NAME_PREFIX;
    public static final String GET_INDEX_QUERY_SUFFIX = " LIMIT 1";
    public static final String COUNT_COMPRESSION_SETTING_QUERY =
      "SELECT Count(" + SETTING_KEY + ") FROM " + SETTINGS_TABLE_NAME + " WHERE " + SETTING_KEY +
      " = '" + SETTING_COMPRESSION + "'";
    public static final String GET_COMPRESSION_SETTING_QUERY =
      "SELECT " + SETTING_VALUE_KEY + " FROM " + SETTINGS_TABLE_NAME + " WHERE " + SETTING_KEY +
      " = '" + SETTING_COMPRESSION + "' LIMIT 1";

    public boolean _upgraded = false;
    public boolean _init = false;

    private static final String CREATE_MODEL_SQL =
      "create table " + MODEL_TABLE_NAME + " (" + MODEL_KEY + " blob not null)";
    private static final String CREATE_SCHEME_SQL =
      "create table " + SCHEME_TABLE_NAME + " (" + SCHEME_KEY + " integer not null)";
    private static final String CREATE_CONFIG_SQL =
      "create table " + CONFIG_TABLE_NAME + " (" + CONFIG_KEY + " integer not null)";
    private static final String CREATE_CLOCK_SQL =
      "create table " + CLOCK_TABLE_NAME + " (" + CLOCK_KEY + " integer not null)";
    private static final String CREATE_INDEX_SQL_PREFIX =
      "create table " + INDEX_TABLE_NAME_PREFIX;
    private static final String CREATE_INDEX_SQL_SUFFIX =
      " (" + INDEX_KEY + " integer not null)";
    private static final String CREATE_SETTINGS_SQL =
      "create table " + SETTINGS_TABLE_NAME + " (" + SETTING_KEY + " text not null, " +
                                                     SETTING_VALUE_KEY + " text not null)";


    public SavedStateDatabaseHelper(Context context) throws PackageManager.NameNotFoundException {
      super(context, DATABASE_NAME, null,
            getPackageManager().getPackageInfo("info.jdavid.games.android.sudoku", 0).versionCode);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
      super.onOpen(db);
      _init = true;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
      db.execSQL(CREATE_MODEL_SQL);
      db.execSQL(CREATE_SCHEME_SQL);
      for (DifficultyLevel level: DifficultyLevel.values()) {
        db.execSQL(CREATE_INDEX_SQL_PREFIX + level.toString() + CREATE_INDEX_SQL_SUFFIX);
      }
      db.execSQL(CREATE_CONFIG_SQL);
      db.execSQL(CREATE_CLOCK_SQL);
      db.execSQL(CREATE_SETTINGS_SQL);
      _upgraded = true;
      _init = true;
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
      if (oldVersion == 1 && newVersion > 1) {
        db.execSQL(CREATE_SCHEME_SQL);
      }
      if (oldVersion < 9 && newVersion > 8) {
        for (DifficultyLevel level: DifficultyLevel.values()) {
          db.execSQL(CREATE_INDEX_SQL_PREFIX + level.toString() + CREATE_INDEX_SQL_SUFFIX);
        }
      }
      if (oldVersion < 17 && newVersion > 16) {
        db.execSQL(CREATE_CONFIG_SQL);
      }
      if (oldVersion < 20 && newVersion > 19) {
        db.execSQL(CREATE_SETTINGS_SQL);
      }
      if (oldVersion < 34 && newVersion > 33) {
        db.execSQL(CREATE_CLOCK_SQL);
      }
      _upgraded = true;
      _init = true;
    }

  }

  void handleException(final Activity activity, final Exception e) {
    Log.w(activity.getClass().getName(), e);
    AlertDialog.Builder builder = new AlertDialog.Builder(activity);
    builder.setTitle(activity.getResources().getString(R.string.error));
    builder.setMessage(R.string.error2);
    final AlertDialog dialog = builder.create();
    dialog.setButton(AlertDialog.BUTTON_POSITIVE, activity.getResources().getString(R.string.ok),
                     new DialogInterface.OnClickListener() {
                       public void onClick(DialogInterface dialog, int which) {
                         dialog.dismiss();
                         sendErrorInfo(activity, e);
                       }
                     });
    dialog.setButton(AlertDialog.BUTTON_NEGATIVE, activity.getResources().getString(R.string.cancel),
                     new DialogInterface.OnClickListener() {
                       public void onClick(DialogInterface dialog, int which) {
                         dialog.dismiss();
                       }
                     });
    dialog.show();
  }

  void sendErrorInfo(final Activity activity, Exception e) {
    Intent intent = new Intent(Intent.ACTION_SEND);
    intent.putExtra(Intent.EXTRA_EMAIL, new String[] {"sudoku@jdavid.info"});
    intent.putExtra(Intent.EXTRA_SUBJECT, "Sudoku Error Information");
    StringWriter swriter = null;
    PrintWriter pwriter = null;
    String stackTrace = null;
    try {
      swriter = new StringWriter();
      pwriter = new PrintWriter(swriter, true);
      e.printStackTrace(pwriter);
      pwriter.flush();
      swriter.flush();
      stackTrace = swriter.toString();
    }
    finally {
      if (pwriter != null) {
        try {
          pwriter.close();
        }
        catch (Exception ignored) {}
      }
      if (swriter != null) {
        try {
          swriter.close();
        }
        catch (Exception ignored) {}
      }
    }
    if (stackTrace == null) {
      stackTrace = e.toString();
    }
    SudokuModel model = null;
    try {
      model = getSudokuModel();
    }
    catch (Exception ignored) {}
    try {
      stackTrace += "\n\nVersion: " +
        activity.getPackageManager().getPackageInfo(
          "info.jdavid.games.android.sudoku", 0).versionName;
    }
    catch (PackageManager.NameNotFoundException ignored) {}
    if (model != null) {
      try {
        String grid = SudokuModelString.getString(model);
        stackTrace += "\n\n" + grid;
      }
      catch (Exception ignored) {}
      try {
        String grid = SudokuModelString.getGrid(model);
        stackTrace += "\n\n" + grid;
      }
      catch (Exception ignored) {}
      try {
        String undos = SudokuModelString.getUndos(model);
        stackTrace += "\n\n" + undos;
      }
      catch (Exception ignored) {}
      try {
        String redos = SudokuModelString.getRedos(model);
        stackTrace += "\n\n" + redos;
      }
      catch (Exception ignored) {}
      try {
        String level = SudokuModelString.getDifficultyLevel(model);
        stackTrace += "\n\n" + level;
      }
      catch (Exception ignored) {}
    }
    try {
      String scheme = ColorScheme.getCurrentColorScheme().name();
      stackTrace += "\n\nColor Scheme: " + scheme;
    }
    catch (Exception ignored) {}
    try {
      String os = System.getProperty("os.vesion");
      stackTrace += "\n\nOS: " + os;
    }
    catch (Exception ignored) {}
    try {
      String mem = "Memory:\n  Total = " +Runtime.getRuntime().totalMemory() +
                   "  Free  = " + Runtime.getRuntime().freeMemory() +
                   "  Max   = " + Runtime.getRuntime().maxMemory();
      stackTrace += "\n\n" + mem;
    }
    catch (Exception ignored) {}

    stackTrace += "\n\n";
    intent.putExtra(Intent.EXTRA_TEXT, stackTrace);
    intent.setType("plain/text");
    activity.startActivity(Intent.createChooser(intent, "Send Sudoku Error Information"));
  }

}

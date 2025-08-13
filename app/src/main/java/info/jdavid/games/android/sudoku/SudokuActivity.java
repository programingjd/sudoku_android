package info.jdavid.games.android.sudoku;

import java.io.InputStreamReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.util.Log;
import android.view.Display;
import android.view.GestureDetector;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.SimpleAdapter;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import info.jdavid.games.android.ContextOrientationManager;
import info.jdavid.games.android.HelpDialog;
import info.jdavid.games.android.MenuDialog;
import info.jdavid.games.android.MessageDialog;
import info.jdavid.games.android.Orientation;
import info.jdavid.games.android.OrientationChangeListener;
import info.jdavid.games.android.ProgressMessageDialog;
import info.jdavid.games.android.Refreshable;
import info.jdavid.games.android.handlers.ClockHandler;
import info.jdavid.games.android.handlers.InvalidateHandler;
import info.jdavid.games.android.handlers.ProgressHandler;
import info.jdavid.games.android.handlers.RefreshHandler;
import info.jdavid.games.android.handlers.SelectHandler;
import info.jdavid.games.android.handlers.ShowDialogHandler;
import info.jdavid.games.android.sudoku.views.ButtonGroup;
import info.jdavid.games.android.sudoku.views.CellOverlayView;
import info.jdavid.games.android.sudoku.views.CellView;
import info.jdavid.games.android.sudoku.views.GridView;
import info.jdavid.games.android.sudoku.views.GridOverlayView;
import info.jdavid.games.sudoku.CellDigitState;
import info.jdavid.games.sudoku.DifficultyLevel;
import info.jdavid.games.sudoku.Digit;
import info.jdavid.games.sudoku.SudokuModel;
import info.jdavid.games.sudoku.SudokuModelString;
import info.jdavid.games.sudoku.SudokuSolver;

public class SudokuActivity extends Activity implements SudokuApplication.MenuListener,
                                                        Refreshable,
                                                        OrientationChangeListener {

  private ProgressHandler _progressHandler = null;
  private SelectHandler _selectHandler = null;

  private ClockHandler _clockHandler = null;

  private ContextOrientationManager _orientationManager = null;
  
  private int _gridPaddingLeft = 0;
  private int _gridPaddingRight = 0;
  private int _gridPaddingTop = 0;
  private int _gridPaddingBottom = 0;
  private int _linePadding = 0;
  private int _gridBorderWidth = 0;
  private int _boxBorderWidth = 0;
  private int _cellBorderWidth = 0;
  private int _cellSize = 0;
  private int _textSize = 0;
  private int _textSize2 = 0;

  private Orientation _orientation = Orientation.PORTRAIT;

  private GestureDetector _flingDetector = null;

  private Lock _restoreLock = new ReentrantLock();
  private Lock _orientationLock = new ReentrantLock();

  private boolean _pausedByMenu = false;
  private boolean _pausedByInfo = false;

  private SudokuModel.Listener _updateHeaderListener = null;
  private InvalidateListener _invalidateListener = null;

  private static final boolean LOG_AD_NETWORK = false;

  public Orientation getOrientation() {
    return _orientation;
  }

  @Override
  public void onConfigurationChanged(Configuration config) {
    super.onConfigurationChanged(config);
  }

  public void onMenuClicked(View view) {
    Intent intent = new Intent(this, SudokuMenuActivity.class);
    //intent.setAction(String.valueOf(getGridOverlayView().getSelectedIndex()));
    startActivity(intent);
  }

  @Override
  public void onCreate(Bundle bundle) {
    super.onCreate(bundle);
    setTheme(android.R.style.Theme_Black_NoTitleBar);
//    setTheme(android.R.style.Theme_Black_NoTitleBar_Fullscreen);
    requestWindowFeature(Window.FEATURE_NO_TITLE);
    _gridBorderWidth = Math.max(1, getResources().getDimensionPixelOffset(R.dimen.twodp));
    _boxBorderWidth = Math.max(1, getResources().getDimensionPixelOffset(R.dimen.twodp));
    _cellBorderWidth = Math.max(1, getResources().getDimensionPixelOffset(R.dimen.onedp));
    _linePadding = getResources().getDimensionPixelSize(R.dimen.line_padding);

    Display display = getWindowManager().getDefaultDisplay();
    int w = display.getWidth();

    int space = w - _gridBorderWidth * 2 - _boxBorderWidth * 6 - _cellBorderWidth * 18;
    _cellSize = (int)Math.floor(space / 9.5);
    _textSize = (int)Math.round(_cellSize * .85);
    _textSize2 = (int)Math.round(_textSize * 1.75);
    _gridPaddingLeft = (space - 9 * _cellSize) / 2;
    _gridPaddingRight = (space - 9 * _cellSize) - _gridPaddingLeft;
    _gridPaddingTop = _gridPaddingLeft;
    _gridPaddingBottom = (int)Math.ceil(_gridPaddingRight * 1.5);

    _linePadding = _gridPaddingBottom;
    
    /*
    _cellSize = getResources().getDimensionPixelSize(R.dimen.cell_size);
    _textSize = getResources().getDimensionPixelSize(R.dimen.text_size);
    _textSize2 = getResources().getDimensionPixelSize(R.dimen.selected_text_size);
    */
    setContentView(R.layout.main);
    // For new admob
    //AdManager.setTestDevices( new String[] { AdManager.TEST_EMULATOR } );
    findViewById(R.id.rootView).setBackgroundColor(getBackgroundColor());
    findViewById(R.id.clockView).setBackgroundColor(getBackgroundColor());
    ((TextView)findViewById(R.id.clockView)).setTextColor(getForegroundColor());
    ((ImageView)findViewById(R.id.menuButton)).setImageDrawable(getMenuDrawable());
    TextView infoHeader = (TextView)findViewById(R.id.infoHeader);
    infoHeader.setBackgroundColor(getBackgroundColor());
    infoHeader.setTextColor(getForegroundColor());
    infoHeader.setOnClickListener(new View.OnClickListener() {
      public void onClick(View view) {
        showMainInfo();
      }
    });
    ((SudokuApplication)getApplication()).addMenuListener(this);
    if (_flingDetector == null) {
      _flingDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
          if (Math.abs(velocityX) > Math.abs(velocityY)) {
            float velocityThreshold = -50 * getResources().getDisplayMetrics().scaledDensity;
            if (velocityX < velocityThreshold) {
              showMainInfo();
              return true;
            }
          }
          return false;
        }
      });
    }
    getRootView().setOnTouchListener(new View.OnTouchListener() {
      @Override
      public boolean onTouch(View v, MotionEvent event) {
        return _flingDetector.onTouchEvent(event);
      }
    });
  }

  @Override
  public void onStart() {
    super.onStart();
    getFrameView().setOnClickListener(new OnRootClickListener());
    TextView rateButton = (TextView)findViewById(R.id.rate);
    String rateLabel = getResources().getString(R.string.rate_app_label);
    String rateLink = getResources().getString(R.string.rate_app_link);
    Spannable spannable = new SpannableString(rateLabel + '\n' + rateLink);
    spannable.setSpan(new ForegroundColorSpan(Color.BLUE), 
                      rateLabel.length() + 1, spannable.length(),
                      Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
    spannable.setSpan(new UnderlineSpan(),
                      rateLabel.length() + 1, spannable.length(),
                      Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
    rateButton.setText(spannable);
    rateButton.setOnClickListener(new View.OnClickListener() {
      public void onClick(View view) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse("https://play.google.com/store/apps/details?id=info.jdavid.games.android.sudoku"));
        intent.setPackage("com.android.vending");
        try {
          startActivity(intent);
        }
        catch (ActivityNotFoundException e) {
          android.util.Log.w(null, e);
        }
      }
    });
/*
    PayPal paypal =
      PayPal.initWithAppID(this.getBaseContext(), "APP-80W284485P519543T", PayPal.ENV_LIVE);
    TextView paypalButton =
      paypal.getPaymentButton(PayPal.BUTTON_294x43, this, PayPal.PAYMENT_TYPE_DONATION);
    ((ViewGroup)findViewById(R.id.donate)).addView(paypalButton);
    paypalButton.setOnClickListener(new View.OnClickListener() {
      public void onClick(View view) {
        PayPalPayment payment = new PayPalPayment();
        payment.setAmount(2.0f);
        payment.setCurrency("USD");
        payment.setRecipient("contact@jdavid.info");
        payment.setItemDescription("Donation for Sudoku for Android.");
        payment.setMerchantName("Sudoku for Android from jdavid.info");
        Intent intent = new Intent(SudokuActivity.this, PayPalActivity.class);
        intent.putExtra(PayPalActivity.EXTRA_PAYMENT_INFO, payment);
        try {
          startActivityForResult(intent, 1);
        }
        catch (ActivityNotFoundException e) {
          android.util.Log.w(null, e);
        }
      }
    });
*/

    SudokuModel model = getGridView().getModel();
    model.addListener(getGridView());
    model.addListener(getGridOverlayView());
    model.addListener(getCellView());
    model.addListener(getCellOverlayView());
    if (_progressHandler == null) {
      try {
        _progressHandler = new ProgressHandler(this);
      }
      catch (Exception e) {
        handleException(e);
      }
    }
  }

  private void startClock() {
    final SudokuApplication application = (SudokuApplication)getApplication();
    if(_clockHandler != null) {
      _clockHandler.removeCallbacksAndMessages(null);
      _clockHandler.sendEmptyMessage(application.clock());
    }
  }

  private void stopClock() {
    if (_clockHandler != null) {
      _clockHandler.removeCallbacksAndMessages(null);
    }
  }

  @Override
  public void onResume() {
    super.onResume();
    final SudokuApplication application = (SudokuApplication)getApplication();
    try {
      application.addProgressListener(_progressHandler);
    }
    catch (Exception e) {
      handleException(e);
    }
    //runOnUiThread(new Runnable() {
      //public void run() {
        try {
          if (!_pausedByMenu && !_pausedByInfo) {
            SudokuModel model = getGridView().getModel();
            try {
              if (model.getDifficulty() == 0) {
                restore();
              }
            }
            catch (Exception e) {
              handleException(e);
            }
          }
          else {
            _pausedByMenu = false;
            _pausedByInfo = false;
          }
        }
        catch (Exception e) {
          handleException(e);
        }
      //}
    //});
    _orientationLock.lock();
    try {
      if (_orientationManager == null) {
        Executors.newSingleThreadExecutor().submit(new Runnable() {
          public void run() {
            _orientationLock.lock();
            try {
              _orientationManager = new ContextOrientationManager(SudokuActivity.this);
              _orientationManager.addOrientationChangeListener(SudokuActivity.this);
            }
            finally {
              _orientationLock.unlock();
            }
          }
        });
      }
      else {
        _orientationManager.addOrientationChangeListener(this);
      }
    }
    finally {
      _orientationLock.unlock();
    }

    _clockHandler = new ClockHandler(getClockView());
    _selectHandler = new SelectHandler(getGridOverlayView());

    try {
      _invalidateListener = new InvalidateListener();
      SudokuModel model = application.getSudokuModel();
      if (model.getDifficulty() != 0) {
        startClock();
      }
      model.addListener(_invalidateListener);
    }
    catch (Exception e) {
      handleException(e);
    }

    final TextView infoHeader = (TextView)findViewById(R.id.infoHeader);
    final Handler updateHandler = new Handler(this.getMainLooper()) {
      public void handleMessage(Message message) {
        if (message.obj instanceof Drawable) {
          infoHeader.setCompoundDrawablesWithIntrinsicBounds((Drawable)message.obj, null,
                                                             getArrowDrawable(), null);
        }
      }
    };
    final UpdateTask updateRunnable = new UpdateTask() {
      public void run() {
        run(false);
      }
      public void run(final boolean forceUpdate) {
        if (forceUpdate ||
            application.showBasicMethodsOnHeader() ||
            application.showErrorsBeforeHighlightOnHeader() ||
            application.showErrorsOnHeader()) {
          Drawable drawable = getInfoDrawable();
          Message message = new Message();
          message.obj = drawable;
          updateHandler.sendMessage(message);
        }
      }
    };
    try {
      updateRunnable.run(true);
      _updateHeaderListener = new SudokuModel.Listener() {
        public void stateChanged() {
          updateRunnable.run();
        }
      };
      SudokuModel model = application.getSudokuModel();
      if (model != null) {
        model.addListener(_updateHeaderListener);
      }
    }
    catch (Exception e) {
      handleException(e);
    }
  }

  @Override
  public boolean onSearchRequested() {
    return false;
  }

  @Override
  public void startSearch(String query, boolean select, Bundle searchData, boolean global) {
  }

  @Override
  public void onPause() {
    stopClock();
    SudokuApplication application = (SudokuApplication)getApplication();
    SudokuModel model = application.getSudokuModel();
    if (_invalidateListener != null) {
      model.removeListener(_invalidateListener);
      _invalidateListener = null;
    }
    if (_clockHandler != null) {
      _clockHandler.removeCallbacksAndMessages(null);
      _clockHandler = null;
    }
    if (_selectHandler != null) {
      _selectHandler.removeCallbacksAndMessages(null);
      _selectHandler = null;
    }
    if (_updateHeaderListener != null) {
      model.removeListener(_updateHeaderListener);
    }
    _orientationLock.lock();
    try {
      if (_orientationManager != null) {
        _orientationManager.removeOrientationChangeListener(this);
      }
    }
    finally {
      _orientationLock.unlock();
    }
    try {
      getCellOverlayView().interruptLongPressThread();
      if (!_pausedByMenu && !_pausedByInfo) {
        application.save();
      }
      if (_progressHandler != null) {
       application.removeProgressListener(_progressHandler);
      }
    }
    catch (Exception e) {
      handleException(e);
    }
    super.onPause();
  }

  @Override
  public void onStop() {
    getFrameView().setOnClickListener(null);
    SudokuModel model = getGridView().getModel();
    model.removeListener(getGridView());
    model.removeListener(getGridOverlayView());
    model.removeListener(getCellView());
    model.removeListener(getCellOverlayView());
    super.onStop();
  }

  @Override
  public void onDestroy() {
    // Workaround for ViewFlipper bug.
    /*
    View view = findViewById(R.id.mobclix);
    if (view != null) {
      ((ViewGroup)view.getParent()).removeView(view);
    }
    */
    try {
      ((SudokuApplication)getApplication()).removeMenuListener(this);
    }
    catch (Exception e) {
      handleException(e);
    }
    super.onDestroy();
  }

  @Override
  public boolean onCreateOptionsMenu(Menu menu) {
    super.onCreateOptionsMenu(menu);
    return true;
  }

  @Override
  public boolean onPrepareOptionsMenu(Menu menu) {
    super.onPrepareOptionsMenu(menu);
    try {
      showMainMenu();
    }
    catch (Exception e) {
      handleException(e);
    }
    return false;
  }

  @Override
  public void onOrientationChanged(Orientation orientation) {
    if (((SudokuApplication)getApplication()).lockOrientation()) {
      orientation = Orientation.PORTRAIT;
    }
    if (_orientation != orientation) {
      _orientation = orientation;
      getGridView().invalidate();
      getGridOverlayView().invalidate();
      getCellView().invalidate();
      getCellOverlayView().invalidate();
    }
  }

  public void showMainMenu() {
    SudokuApplication application = (SudokuApplication)getApplication();
    if (!application.isInProgress() && application.getSudokuModel().getDifficulty() > 0) {
      _pausedByMenu = true;
      Intent intent = new Intent(this, SudokuMenuActivity.class);
      intent.setAction(String.valueOf(getGridOverlayView().getSelectedIndex()));
      startActivity(intent);
    }
  }
  
  public void showMainInfo() {
    SudokuApplication application = (SudokuApplication)getApplication();
    if (!application.isInProgress()) {
      _pausedByInfo = true;
      Intent intent = new Intent(SudokuActivity.this, SudokuInfoActivity.class);
      startActivity(intent);
    }
  }

  public View getRootView() {
    return findViewById(R.id.rootView);
  }

  public GridView getGridView() {
    return (GridView)findViewById(R.id.gridView);
  }

  public CellView getCellView() {
    return (CellView)findViewById(R.id.cellView);
  }

  public GridOverlayView getGridOverlayView() {
    return (GridOverlayView)findViewById(R.id.gridOverlay);
  }

  public CellOverlayView getCellOverlayView() {
    return (CellOverlayView)findViewById(R.id.cellOverlay);
  }

  public LinearLayout getFrameView() {
    return (LinearLayout)findViewById(R.id.rootView);
  }
  public TextView getClockView() {
    return (TextView)findViewById(R.id.clockView);
  }

  public int getGridPaddingLeft() {
    return _gridPaddingLeft;
  }

  public int getGridPaddingTop() {
    return _gridPaddingTop;
  }

  public int getGridPaddingRight() {
    return _gridPaddingRight;
  }

  public int getGridPaddingBottom() {
    return _gridPaddingBottom;
  }

  public int getLinePadding() {
    return _linePadding;
  }

  public int getGridBorderWidth() {
    return _gridBorderWidth;
  }

  public int getBoxBorderWidth() {
    return _boxBorderWidth;
  }

  public int getCellBorderWidth() {
    return _cellBorderWidth;
  }

  public int getCellSize() {
    return _cellSize;
  }

  public int getTextSize() {
    return _textSize;
  }

  public int getSelectionTextSize() {
    return _textSize2;
  }

  public int getSelectionColor() {
    return ColorScheme.getCurrentColorScheme().getColor(this,
                                                        ColorScheme.ColorCategory.GRID_SELECTION);
  }

  public int getHighlightColor() {
    return ColorScheme.getCurrentColorScheme().getColor(this,
                                                        ColorScheme.ColorCategory.GRID_HIGHLIGHT);
  }

  public int getBackgroundColor() {
    return ColorScheme.getCurrentColorScheme().getColor(this,
                                                        ColorScheme.ColorCategory.GRID_BACKGROUND);
  }

  public int getForegroundColor() {
    return ColorScheme.getCurrentColorScheme().getColor(this,
                                                        ColorScheme.ColorCategory.GRID_FOREGROUND);
  }

  public Drawable getArrowDrawable() {
    return ColorScheme.getCurrentColorScheme().
      getDrawable(this, ColorScheme.ImageCategory.ARROW_RIGHT);
  }

  public Drawable getLightbulbDrawable() {
    return ColorScheme.getCurrentColorScheme().
      getDrawable(this, ColorScheme.ImageCategory.LIGHTBULB);
  }

  public Drawable getMenuDrawable() {
    return ColorScheme.getCurrentColorScheme().
      getDrawable(this, ColorScheme.ImageCategory.MENU);
  }

  public Drawable getErrorDrawable() {
    return getResources().getDrawable(R.drawable.error);
  }

  public Drawable getError2Drawable() {
    return getResources().getDrawable(R.drawable.error2);
  }

  public Drawable getNoErrorDrawable() {
    return getResources().getDrawable(R.drawable.no_error);
  }

  public Drawable getNoError2Drawable() {
    return getResources().getDrawable(R.drawable.no_error2);
  }

  public Drawable getEmptyDrawable() {
    return getResources().getDrawable(R.drawable.empty);
  }

  public int getBorderColor() {
    return ColorScheme.getCurrentColorScheme().getColor(this,
                                                        ColorScheme.ColorCategory.GRID_BORDER);
  }

  private SudokuModel preRestore() {
    SudokuApplication app = (SudokuApplication)getApplication();
    return app.restore();

  }

  private void postRestore(SudokuModel model) {
    SudokuApplication app = (SudokuApplication)getApplication();
    if (model == null || model.getDifficulty() == 0) {
      if (!app.isInProgress()) {
        new ShowDialogHandler(this).sendEmptyMessage(DialogID.SELECT_INIT_DIFFICULTY.ordinal());
      }
    }
    else {
      app.setSudokuModel(model);
      startClock();
    }
  }

  public void restore() {
    try {
      SudokuApplication app = (SudokuApplication)getApplication();
      final boolean first = app.isFirstLaunchSinceUpgrade();
      if (first) {
        showDialog(DialogID.CHANGELOG.ordinal());
      }
      final ColorScheme colorScheme = ColorScheme.getCurrentColorScheme();
      //final SudokuModel model = preRestore();
      Executors.newSingleThreadExecutor().submit(new Runnable() {
        public void run() {
          try {
            final SudokuModel model = preRestore();
            _restoreLock.lock();
            try {
              postRestore(model);
              //postRestore(null);
            }
            finally {
              _restoreLock.unlock();
            }
            if (colorScheme != ColorScheme.getCurrentColorScheme()) {
              new RefreshHandler(SudokuActivity.this).sendEmptyMessage(0);
            }
          }
          catch (Exception e) {
            runOnUiThread(new Runnable() {
              @Override
              public void run() {
                handleException(e);
              }
            });
          }
        }
      });
    }
    catch (Exception e) {
      handleException(e);
    }
  }

  @Override
  public Dialog onCreateDialog(int id) {
    try {
      if (id == DialogID.NO_ERROR_MESSAGE.ordinal()) {
        MessageDialog dialog = new MessageDialog(this);
        dialog.setMessage(getResources().getString(R.string.no_mistake));
        return dialog;
      }
      else if (id == DialogID.NO_EASY_NEXT_MESSAGE.ordinal()) {
        MessageDialog dialog = new MessageDialog(this);
        dialog.setMessage(getResources().getString(R.string.no_easy_next));
        return dialog;
      }
      else if (id == DialogID.PROGRESS_GENERATING.ordinal()) {
        ProgressMessageDialog progressDialog = new ProgressMessageDialog(this);
        progressDialog.setMessage(getResources().getString(R.string.progress));
        return progressDialog;
      }
      else if (id == DialogID.PROGRESS_RESTORING.ordinal()) {
        ProgressMessageDialog progressDialog = new ProgressMessageDialog(this);
        progressDialog.setMessage(getResources().getString(R.string.progress2));
        return progressDialog;
      }
      else if (id == DialogID.CHANGELOG.ordinal()) {
        final MenuDialog dialog = new MenuDialog(this, false) {
          public void onStart() {
            _restoreLock.lock();
            super.onStart();
          }
          public void onStop() {
            super.onStop();
            _restoreLock.unlock();
          }
        };
        final View content = getLayoutInflater().inflate(R.layout.changelog, null);
        dialog.setContentView(content);
        dialog.setTitle(R.string.changelog_title);
        content.findViewById(R.id.neutral).setOnClickListener(new View.OnClickListener() {
          public void onClick(View view) {
            removeDialog(DialogID.CHANGELOG.ordinal());
          }
        });
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
        return dialog;
      }
      else if (id == DialogID.SELECT_INIT_DIFFICULTY.ordinal()) {
        final MenuDialog dialog = new MenuDialog(this, false);
        final View content = getLayoutInflater().inflate(R.layout.init_menu, null);
        dialog.setContentView(content);
        dialog.setTitle(R.string.difficulty);
        final Spinner spinner = (Spinner)content.findViewById(R.id.color_schemes);
        SpinnerAdapter adapter = createColorSchemeAdapter();
        spinner.setAdapter(adapter);
        spinner.setSelection(ColorScheme.getCurrentColorScheme().ordinal());
        float scale = getResources().getDisplayMetrics().scaledDensity;
        final ButtonGroup group = new ButtonGroup();
        RadioButton btn1 = (RadioButton)content.findViewById(R.id.difficulty1);
        btn1.setText(buildSpannable(R.string.difficulty1, R.string.difficulty1_description, scale));
        group.add(btn1);
        RadioButton btn2 = (RadioButton)content.findViewById(R.id.difficulty2);
        btn2.setText(buildSpannable(R.string.difficulty2, R.string.difficulty2_description, scale));
        group.add(btn2);
        RadioButton btn3 = (RadioButton)content.findViewById(R.id.difficulty3);
        btn3.setText(buildSpannable(R.string.difficulty3, R.string.difficulty3_description, scale));
        group.add(btn3);
        RadioButton btn4 = (RadioButton)content.findViewById(R.id.difficulty4);
        btn4.setText(buildSpannable(R.string.difficulty4, R.string.difficulty4_description, scale));
        group.add(btn4);
        RadioButton btn5 = (RadioButton)content.findViewById(R.id.difficulty5);
        btn5.setText(buildSpannable(R.string.difficulty5, R.string.difficulty5_description, scale));
        group.add(btn5);
        RadioButton btn6 = (RadioButton)content.findViewById(R.id.difficulty6);
        btn6.setText(buildSpannable(R.string.difficulty6, R.string.difficulty6_description, scale));
        group.add(btn6);
        Button okButton = (Button)content.findViewById(R.id.positive);
        okButton.setOnClickListener(new View.OnClickListener() {
                                      public void onClick(View view) {
                                        CompoundButton button = group.getSelectedButton();
                                        if (button != null) {
                                          ColorScheme scheme = null;
                                          Object o = spinner.getSelectedItem();
                                          if (o instanceof Map) {
                                            scheme =
                                              (ColorScheme)((Map)o).get(ColorScheme.VALUE_KEY);
                                          }
                                          removeDialog(DialogID.SELECT_INIT_DIFFICULTY.ordinal());
                                          if (scheme != null) {
                                            setColorScheme(scheme);
                                          }
                                          menuClicked(button.getTag().toString());
                                        }
                                      }
                                    });
        return dialog;
      }
      else if (id == DialogID.SELECT_DIFFICULTY_OPTION.ordinal()) {
        final MenuDialog dialog = new MenuDialog(this, true);
        final View content = getLayoutInflater().inflate(R.layout.new_menu, null);
        dialog.setContentView(content);
        dialog.setTitle(R.string.difficulty);
        final Spinner spinner = (Spinner)content.findViewById(R.id.color_schemes);
        SpinnerAdapter adapter = createColorSchemeAdapter();
        spinner.setAdapter(adapter);
        spinner.setSelection(ColorScheme.getCurrentColorScheme().ordinal());
        float scale = getResources().getDisplayMetrics().scaledDensity;
        final ButtonGroup group = new ButtonGroup();
        RadioButton btn1 = (RadioButton)content.findViewById(R.id.difficulty1);
        btn1.setText(buildSpannable(R.string.difficulty1, R.string.difficulty1_description, scale));
        group.add(btn1);
        RadioButton btn2 = (RadioButton)content.findViewById(R.id.difficulty2);
        btn2.setText(buildSpannable(R.string.difficulty2, R.string.difficulty2_description, scale));
        group.add(btn2);
        RadioButton btn3 = (RadioButton)content.findViewById(R.id.difficulty3);
        btn3.setText(buildSpannable(R.string.difficulty3, R.string.difficulty3_description, scale));
        group.add(btn3);
        RadioButton btn4 = (RadioButton)content.findViewById(R.id.difficulty4);
        btn4.setText(buildSpannable(R.string.difficulty4, R.string.difficulty4_description, scale));
        group.add(btn4);
        RadioButton btn5 = (RadioButton)content.findViewById(R.id.difficulty5);
        btn5.setText(buildSpannable(R.string.difficulty5, R.string.difficulty5_description, scale));
        group.add(btn5);
        RadioButton btn6 = (RadioButton)content.findViewById(R.id.difficulty6);
        btn6.setText(buildSpannable(R.string.difficulty6, R.string.difficulty6_description, scale));
        group.add(btn6);
        Button okButton = (Button)content.findViewById(R.id.positive);
        okButton.setOnClickListener(new View.OnClickListener() {
                                      public void onClick(View view) {
                                        CompoundButton button = group.getSelectedButton();
                                        if (button != null) {
                                          ColorScheme scheme = null;
                                          Object o = spinner.getSelectedItem();
                                          if (o instanceof Map) {
                                            scheme =
                                              (ColorScheme)((Map)o).get(ColorScheme.VALUE_KEY);
                                          }
                                          dismissDialog(
                                            DialogID.SELECT_DIFFICULTY_OPTION.ordinal());
                                          if (scheme != null) {
                                            setColorScheme(scheme);
                                          }
                                          menuClicked(button.getTag().toString());
                                        }
                                      }
                                    });
        Button cancelButton = (Button)content.findViewById(R.id.negative);
        cancelButton.setOnClickListener(new View.OnClickListener() {
                                          public void onClick(View view) {
                                            dismissDialog(
                                              DialogID.SELECT_DIFFICULTY_OPTION.ordinal());
                                          }
                                        });
        return dialog;
      }
      else if (id == DialogID.SELECT_RESET_OPTION.ordinal()) {
        final MenuDialog dialog = new MenuDialog(this, true);
        final View content = getLayoutInflater().inflate(R.layout.reset_menu, null);
        dialog.setContentView(content);
        dialog.setTitle(R.string.reset);
        final ButtonGroup group = new ButtonGroup();
        group.add((RadioButton)content.findViewById(R.id.reset_selected));
        group.add((RadioButton)content.findViewById(R.id.reset_all));
        group.add((RadioButton)content.findViewById(R.id.reset_to_error));
        group.add((RadioButton)content.findViewById(R.id.reset_to_highlight));
        Button okButton = (Button)content.findViewById(R.id.positive);
        okButton.setOnClickListener(new View.OnClickListener() {
                                      public void onClick(View view) {
                                        CompoundButton button = group.getSelectedButton();
                                        if (button != null) {
                                          dismissDialog(DialogID.SELECT_RESET_OPTION.ordinal());
                                          menuClicked(button.getTag().toString());
                                        }
                                      }
                                    });
        Button cancelButton = (Button)content.findViewById(R.id.negative);
        cancelButton.setOnClickListener(new View.OnClickListener() {
                                          public void onClick(View view) {
                                            dismissDialog(
                                              DialogID.SELECT_RESET_OPTION.ordinal());
                                          }
                                        });
        return dialog;
      }
      else if (id == DialogID.SELECT_HELP_OPTION.ordinal()) {
        final MenuDialog dialog = new MenuDialog(this, true);
        final View content = getLayoutInflater().inflate(R.layout.help_menu, null);
        dialog.setContentView(content);
        dialog.setTitle(R.string.help);
        final ButtonGroup group = new ButtonGroup();
        RadioButton btn = ((RadioButton)content.findViewById(R.id.help_about));
        btn.setChecked(true);
        group.add(btn);
        group.add((RadioButton)content.findViewById(R.id.help_doc));
        group.add((RadioButton)content.findViewById(R.id.help_status));
        Button okButton = (Button)content.findViewById(R.id.positive);
        okButton.setOnClickListener(new View.OnClickListener() {
                                      public void onClick(View view) {
                                        CompoundButton button = group.getSelectedButton();
                                        if (button != null) {
                                          dismissDialog(DialogID.SELECT_HELP_OPTION.ordinal());
                                          menuClicked(button.getTag().toString());
                                        }
                                      }
                                    });
        Button cancelButton = (Button)content.findViewById(R.id.negative);
        cancelButton.setOnClickListener(new View.OnClickListener() {
                                          public void onClick(View view) {
                                            dismissDialog(
                                              DialogID.SELECT_HELP_OPTION.ordinal());
                                          }
                                        });
        return dialog;
      }
      else if (id == DialogID.SELECT_SOLUTION_OPTION.ordinal()) {
        final MenuDialog dialog = new MenuDialog(this, true);
        final View content = getLayoutInflater().inflate(R.layout.solution_menu, null);
        dialog.setContentView(content);
        dialog.setTitle(R.string.solve);
        final ButtonGroup group = new ButtonGroup();
        group.add((RadioButton)content.findViewById(R.id.solve_next));
        group.add((RadioButton)content.findViewById(R.id.solve_all));
        group.add((RadioButton)content.findViewById(R.id.solve_selected));        
        Button okButton = (Button)content.findViewById(R.id.positive);
        okButton.setOnClickListener(new View.OnClickListener() {
                                      public void onClick(View view) {
                                        CompoundButton button = group.getSelectedButton();
                                        if (button != null) {
                                          dismissDialog(DialogID.SELECT_SOLUTION_OPTION.ordinal());
                                          menuClicked(button.getTag().toString());
                                        }
                                      }
                                    });
        Button cancelButton = (Button)content.findViewById(R.id.negative);
        cancelButton.setOnClickListener(new View.OnClickListener() {
                                          public void onClick(View view) {
                                            dismissDialog(
                                              DialogID.SELECT_SOLUTION_OPTION.ordinal());
                                          }
                                        });
        return dialog;
      }
      else if (id == DialogID.HELP_ABOUT.ordinal()) {
        final MenuDialog dialog = new MenuDialog(this, true);
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);
        final View content = getLayoutInflater().inflate(R.layout.about, null);
        dialog.setContentView(content);
        TextView view = (TextView)content.findViewById(R.id.email);
        view.setText("sudoku@jdavid.info");
        view = (TextView)content.findViewById(R.id.url);
        view.setText("http://jdavid.info/android");
        view = (TextView)content.findViewById(R.id.version);
        view.setText(view.getText() +
          getPackageManager().getPackageInfo("info.jdavid.games.android.sudoku", 0).versionName);
        return dialog;
      }
      else if (id == DialogID.HELP_DOCUMENTATION.ordinal()) {
        final int[] ids = { R.raw.help1, R.raw.help2, R.raw.help3, R.raw.help4, R.raw.help5 };
        String help = getHelpXMLAsString(ids[0]);
        final View content = getLayoutInflater().inflate(R.layout.help, null);
        final WebView helpView = (WebView)content.findViewById(R.id.helpView);
        helpView.getSettings().setBuiltInZoomControls(true);
        //helpView.setInitialScale(150);
        helpView.loadDataWithBaseURL("fake://url", help, "text/html", "utf-8", null);
        helpView.setBackgroundColor(0);
        helpView.setTag(0);
        final Dialog dialog = new HelpDialog(this);
        dialog.setContentView(content);
        View closeButton = content.findViewById(R.id.closeHelpBtn);
        closeButton.setOnClickListener(new View.OnClickListener() {
          public void onClick(View view) {
            dismissDialog(DialogID.HELP_DOCUMENTATION.ordinal());
          }
        });
        final View prevButton = content.findViewById(R.id.prevHelpBtn);
        prevButton.setEnabled(false);
        final View nextButton = content.findViewById(R.id.nextHelpBtn);
        prevButton.setOnClickListener(new View.OnClickListener() {
          public void onClick(View view) {
            int id = (Integer)helpView.getTag() - 1;
            helpView.setTag(id);
            if (id == 0) {
              prevButton.setEnabled(false);
            }
            nextButton.setEnabled(true);
            String help = getHelpXMLAsString(ids[id]);
            helpView.loadDataWithBaseURL("fake//url", help, "text/html", "utf-8", null);
          }
        });
        nextButton.setOnClickListener(new View.OnClickListener() {
          public void onClick(View view) {
            int id = (Integer)helpView.getTag() + 1;
            helpView.setTag(id);
            if (id == (ids.length - 1)) {
              nextButton.setEnabled(false);
            }
            prevButton.setEnabled(true);
            String help = getHelpXMLAsString(ids[id]);
            helpView.loadDataWithBaseURL("fake//url", help, "text/html", "utf-8", null);
          }
        });
        return dialog;
      }
      else if (id == DialogID.HELP_STATUS.ordinal()) {
        final MenuDialog dialog = new MenuDialog(this, true);
        final View content = getLayoutInflater().inflate(R.layout.status, null);
        dialog.setContentView(content);
        dialog.setTitle(R.string.status);
        View link = content.findViewById(R.id.send);
        link.setOnClickListener(new View.OnClickListener() {
                                  public void onClick(View view) {
                                    SudokuModel model = getGridView().getModel();
                                    if (model != null) {
                                      sendModelInfo(model);
                                    }
                                  }
                                });
        Button closeButton = (Button)content.findViewById(R.id.neutral);
        closeButton.setOnClickListener(new View.OnClickListener() {
                                         public void onClick(View view) {
                                           dismissDialog(
                                             DialogID.HELP_STATUS.ordinal());
                                         }
                                       });
        return dialog;
      }
      else {
        throw new IllegalArgumentException();
      }
    }
    catch(Exception e) {
      handleException(e);
      return null;
    }
  }

  @Override
  public void onPrepareDialog(int id, Dialog dialog) {
    try {
      if (id == DialogID.SELECT_INIT_DIFFICULTY.ordinal()) {
        RadioButton btn1 = (RadioButton)dialog.findViewById(R.id.difficulty1);
        btn1.setChecked(true);
      }
      else if (id == DialogID.SELECT_DIFFICULTY_OPTION.ordinal()) {
        SudokuModel model = getGridView().getModel();
        switch (model.getDifficultyLevel()) {
          case CASUAL: {
            RadioButton btn1 = (RadioButton)dialog.findViewById(R.id.difficulty1);
            btn1.setChecked(true);
            break;
          }
          case NORMAL: {
            RadioButton btn2 = (RadioButton)dialog.findViewById(R.id.difficulty2);
            btn2.setChecked(true);
            break;
          }
          case INTERMEDIATE: {
            RadioButton btn3 = (RadioButton)dialog.findViewById(R.id.difficulty3);
            btn3.setChecked(true);
            break;
          }
          case ADVANCED: {
            RadioButton btn4 = (RadioButton)dialog.findViewById(R.id.difficulty4);
            btn4.setChecked(true);
            break;
          }
          case EXPERT: {
            RadioButton btn5 = (RadioButton)dialog.findViewById(R.id.difficulty5);
            btn5.setChecked(true);
            break;
          }
          case CHALLENGE: {
            RadioButton btn6 = (RadioButton)dialog.findViewById(R.id.difficulty6);
            btn6.setChecked(true);
            break;
          }
        }
        Spinner spinner = (Spinner)dialog.findViewById(R.id.color_schemes);
        spinner.setSelection(ColorScheme.getCurrentColorScheme().ordinal());
      }
      else if (id == DialogID.SELECT_RESET_OPTION.ordinal()) {
        final int index = getGridOverlayView().getSelectedIndex();
        SudokuModel model = getGridView().getModel();
        boolean enableSelected = index != -1 &&
                                 /*model.isCellDigitSet(index) &&*/
                                 model.getCellDigitState(index, model.getCellSetDigit(index)) !=
                                                                            CellDigitState.ORIGINAL;
        if (enableSelected) {
          boolean allUnset = true;
          for (Digit digit: Digit.getAllDigits()) {
            if (model.getCellDigitState(index, digit) != CellDigitState.UNSET) {
              allUnset = false;
              break;
            }
          }
          if (allUnset) {
            enableSelected = false;
          }
        }
        dialog.findViewById(R.id.reset_selected).setEnabled(enableSelected);
        if (enableSelected) {
          ((RadioButton)dialog.findViewById(R.id.reset_selected)).setChecked(true);
        }
        else {
          ((RadioButton)dialog.findViewById(R.id.reset_all)).setChecked(true);
        }
        dialog.findViewById(R.id.reset_to_highlight).setEnabled(model.hasHighlights());
      }
      else if (id == DialogID.SELECT_SOLUTION_OPTION.ordinal()) {
        SudokuModel model = getGridView().getModel();
        final int index = getGridOverlayView().getSelectedIndex();
        boolean enableSelected = index != -1;
        if (enableSelected) {
          Digit digit = model.getCellSetDigit(index);
          if (digit != null) {
            CellDigitState state = model.getCellDigitState(index, digit);
            if (state == CellDigitState.ORIGINAL || state == CellDigitState.SOLVED) {
              enableSelected = false;
            }
          }
        }
        dialog.findViewById(R.id.solve_selected).setEnabled(enableSelected);
        boolean enableNext = model.getNumberOfEmptyCells() > 0;
        dialog.findViewById(R.id.solve_next).setEnabled(enableNext);
        if (enableSelected) {
          ((RadioButton)dialog.findViewById(R.id.solve_selected)).setChecked(true);
        }
        else {
          if (enableNext) {
            ((RadioButton)dialog.findViewById(R.id.solve_next)).setChecked(true);
          }
          else {
            ((RadioButton)dialog.findViewById(R.id.solve_all)).setChecked(true);            
          }
        }
      }
      else if (id == DialogID.HELP_DOCUMENTATION.ordinal()) {
        WebView helpView = (WebView)dialog.findViewById(R.id.helpView);
        String help = getHelpXMLAsString(R.raw.help1);
        helpView.loadDataWithBaseURL("fake://url", help, "text/html", "utf-8", null);
        helpView.setTag(0);
        dialog.findViewById(R.id.prevHelpBtn).setEnabled(false);
        dialog.findViewById(R.id.nextHelpBtn).setEnabled(true);
      }
      else if (id == DialogID.HELP_STATUS.ordinal()) {
        TextView view = (TextView)dialog.findViewById(R.id.status_difficulty);
        SudokuModel model = getGridView().getModel();
        switch (model.getDifficultyLevel()) {
          case CASUAL: {
            view.setText(R.string.difficulty1);
            break;
          }
          case NORMAL: {
            view.setText(R.string.difficulty2);
            break;
          }
          case INTERMEDIATE: {
            view.setText(R.string.difficulty3);
            break;
          }
          case ADVANCED: {
            view.setText(R.string.difficulty4);
            break;
          }
          case EXPERT: {
            view.setText(R.string.difficulty5);
            break;
          }
          case CHALLENGE: {
            view.setText(R.string.difficulty6);
            break;
          }
        }
        view = (TextView)dialog.findViewById(R.id.status_difficulty_index);
        view.setText(String.valueOf(model.getDifficulty()));
        view = (TextView)dialog.findViewById(R.id.status_errors);
        view.setText(String.valueOf(model.getNumberOfErrors()));
      }
    }
    catch(Exception e) {
      handleException(e);
    }
  }

  @Override
  public boolean onKeyDown(int keyCode, KeyEvent event) {
    if (keyCode == KeyEvent.KEYCODE_SEARCH) {
      onSearchRequested();
      return true;
    }
    if (Build.VERSION.SDK_INT < 5 &&
        keyCode == KeyEvent.KEYCODE_BACK && event.getRepeatCount() == 0) {
      onBackPressed();
      return true;
    }
    int index = getGridOverlayView().getSelectedIndex();
    if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
      if (index == -1) {
        index = 0;
      }
      if (--index < 0) {
        index += 81;
      }
      getGridOverlayView().setSelectedIndex(index);
      return true;
    }
    else if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
      if (index == -1) {
        index = 80;
      }
      if (++index > 80) {
        index -= 81;
      }
      getGridOverlayView().setSelectedIndex(index);
      return true;
    }
    else if (keyCode == KeyEvent.KEYCODE_DPAD_UP) {
      if (index == -1) {
        index = 85;
      }
      index -= 9;
      if (index < 0) {
        index += 81;
      }
      getGridOverlayView().setSelectedIndex(index);
      return true;
    }
    else if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
      if (index == -1) {
        index = -5;
      }
      index += 9;
      if (index > 80) {
        index -= 81;
      }
      getGridOverlayView().setSelectedIndex(index);      
      return true;
    }
    if (index != -1) {
      Rect rect = null;
      if (keyCode == KeyEvent.KEYCODE_1) {
        rect = getCellView().digitToRect(Digit.ONE);
      }
      else if (keyCode == KeyEvent.KEYCODE_2) {
        rect = getCellView().digitToRect(Digit.TWO);
      }
      else if (keyCode == KeyEvent.KEYCODE_3) {
        rect = getCellView().digitToRect(Digit.THREE);
      }
      else if (keyCode == KeyEvent.KEYCODE_4) {
        rect = getCellView().digitToRect(Digit.FOUR);
      }
      else if (keyCode == KeyEvent.KEYCODE_5) {
        rect = getCellView().digitToRect(Digit.FIVE);
      }
      else if (keyCode == KeyEvent.KEYCODE_6) {
        rect = getCellView().digitToRect(Digit.SIX);
      }
      else if (keyCode == KeyEvent.KEYCODE_7) {
        rect = getCellView().digitToRect(Digit.SEVEN);
      }
      else if (keyCode == KeyEvent.KEYCODE_8) {
        rect = getCellView().digitToRect(Digit.EIGHT);
      }
      else if (keyCode == KeyEvent.KEYCODE_9) {
        rect = getCellView().digitToRect(Digit.NINE);
      }
      if (rect != null) {
        MotionEvent e = MotionEvent.obtain(10, new Date().getTime(), MotionEvent.ACTION_MOVE,
                                           rect.exactCenterX(), rect.exactCenterY(), 0);
        getCellOverlayView().onTouchEvent(e);
        return true;
      }
    }
    return super.onKeyDown(keyCode, event);
  }

  @Override
  public boolean onKeyUp(int keyCode, KeyEvent event) {
    int index = getGridOverlayView().getSelectedIndex();
    if (index != -1) {
      Rect rect = null;
      if (keyCode == KeyEvent.KEYCODE_1) {
        rect = getCellView().digitToRect(Digit.ONE);
      }
      else if (keyCode == KeyEvent.KEYCODE_2) {
        rect = getCellView().digitToRect(Digit.TWO);
      }
      else if (keyCode == KeyEvent.KEYCODE_3) {
        rect = getCellView().digitToRect(Digit.THREE);
      }
      else if (keyCode == KeyEvent.KEYCODE_4) {
        rect = getCellView().digitToRect(Digit.FOUR);
      }
      else if (keyCode == KeyEvent.KEYCODE_5) {
        rect = getCellView().digitToRect(Digit.FIVE);
      }
      else if (keyCode == KeyEvent.KEYCODE_6) {
        rect = getCellView().digitToRect(Digit.SIX);
      }
      else if (keyCode == KeyEvent.KEYCODE_7) {
        rect = getCellView().digitToRect(Digit.SEVEN);
      }
      else if (keyCode == KeyEvent.KEYCODE_8) {
        rect = getCellView().digitToRect(Digit.EIGHT);
      }
      else if (keyCode == KeyEvent.KEYCODE_9) {
        rect = getCellView().digitToRect(Digit.NINE);
      }
      if (rect != null) {
        MotionEvent e = MotionEvent.obtain(10, new Date().getTime(), MotionEvent.ACTION_UP,
                                           rect.exactCenterX(), rect.exactCenterY(), 0);
        getCellOverlayView().onTouchEvent(e);
        return true;
      }
    }
    return super.onKeyUp(keyCode, event);
  }

  //@Override
  public void onBackPressed() {
    // can't call super.onBackPressed() because it doesn't exist on sdk 1.6
    //super.onBackPressed();
    finish();
  }

  private void generateNewSudokuModel(final DifficultyLevel difficultyLevel) {
    Thread thread = new Thread() {
      public void run() {
        SudokuApplication app = (SudokuApplication)getApplication();
        try {
          SudokuModel model = app.getNewSudokuModel(difficultyLevel);
            //app.generateNewSudokuModel(difficultyLevel);
          if (model != null) {
            app.setSudokuModel(model);
            app.setClock(0);
            if (_selectHandler != null) _selectHandler.sendEmptyMessage(-1);
            startClock();
          }
        }
        catch (Exception e) {
          runOnUiThread(new Runnable() {
            @Override
            public void run() {
              handleException(e);
            }
          });
        }
      }
    };
    thread.start();
  }

  public void menuClicked(String tag) {
    try {
      if ("UNDO".equals(tag)) {
        SudokuModel model = getGridView().getModel();
        model.undo();
      }
      else if ("REDO".equals(tag)) {
        SudokuModel model = getGridView().getModel();
        model.redo();
      }
      else if ("RESET".equals(tag) || "RESET_SELECTED".equals(tag)) {
        int index = getGridOverlayView().getSelectedIndex();
        SudokuModel model = getGridView().getModel();
        model.reset(index);
      }
      else if ("RESET_ALL".equals(tag)) {
        SudokuModel model = getGridView().getModel();
        model.reset(-1);
      }
      else if ("RESET_TO_HIGHLIGHT".equals(tag)) {
        SudokuModel model = getGridView().getModel();
        int index = model.resetToLastHighlight();
        getGridOverlayView().setSelectedIndex(index);
      }
      else if ("RESET_TO_ERROR".equals(tag)) {
        SudokuModel model = getGridView().getModel();
        int index = model.resetToFirstMistake();
        if (index == -1) {
          showDialog(DialogID.NO_ERROR_MESSAGE.ordinal());
          new Thread() {
            public void run() {
              try {
                Thread.sleep(1000);
              }
              catch (InterruptedException ignored) {}
              finally {
                dismissDialog(DialogID.NO_ERROR_MESSAGE.ordinal());
              }
            }
          }.start();
        }
        else {
          getGridOverlayView().setSelectedIndex(index);
        }
      }
      else if ("NEW".equals(tag)) {
        SudokuModel model = getGridView().getModel();
        generateNewSudokuModel(model.getDifficultyLevel());
      }
      else if ("DIFFICULTY1".equals(tag)) {
        generateNewSudokuModel(DifficultyLevel.CASUAL);
      }
      else if ("DIFFICULTY2".equals(tag)) {
        generateNewSudokuModel(DifficultyLevel.NORMAL);
      }
      else if ("DIFFICULTY3".equals(tag)) {
        generateNewSudokuModel(DifficultyLevel.INTERMEDIATE);
      }
      else if ("DIFFICULTY4".equals(tag)) {
        generateNewSudokuModel(DifficultyLevel.ADVANCED);
      }
      else if ("DIFFICULTY5".equals(tag)) {
        generateNewSudokuModel(DifficultyLevel.EXPERT);
      }
      else if ("DIFFICULTY6".equals(tag)) {
        generateNewSudokuModel(DifficultyLevel.CHALLENGE);
      }
      else if ("SOLUTION".equals(tag) || "SOLVE_NEXT".equals(tag)) {
        SudokuModel model = getGridView().getModel();
        if (model.getNumberOfEmptyCells() > 0) {
          SudokuSolver solver = new SudokuSolver(model.getSudoku());
          SudokuSolver.SolvedCell solved = solver.suggestNext();
          if (solved != null) {
            model.setCellDigitState(solved.getIndex(), solved.getValue(), CellDigitState.SOLVED);
            getGridOverlayView().setSelectedIndex(solved.getIndex());
          }
          else {
            showDialog(DialogID.NO_EASY_NEXT_MESSAGE.ordinal());
            new Thread() {
              public void run() {
                try {
                  Thread.sleep(1000);
                }
                catch (InterruptedException ignored) {}
                finally {
                  dismissDialog(DialogID.NO_EASY_NEXT_MESSAGE.ordinal());
                }
              }
            }.start();
          }
        }
        else {
          int index = getGridOverlayView().getSelectedIndex();
          model.solve(index);
        }
      }
      else if ("SOLVE_SELECTED".equals(tag)) {
        int index = getGridOverlayView().getSelectedIndex();
        SudokuModel model = getGridView().getModel();
        model.solve(index);
      }
      else if ("SOLVE_ALL".equals(tag)) {
        SudokuModel model = getGridView().getModel();
        model.solve(-1);
      }
      else if ("HELP".equals(tag) || "HELP_DOC".equals(tag)) {
        showDialog(DialogID.HELP_DOCUMENTATION.ordinal());
      }
      else if ("HELP_ABOUT".equals(tag)) {
        showDialog(DialogID.HELP_ABOUT.ordinal());
      }
      else if ("HELP_STATUS".equals(tag)) {
        showDialog(DialogID.HELP_STATUS.ordinal());
      }
    }
    catch (Exception e) {
      handleException(e);
    }
  }

  public void menuLongClicked(String tag) {
    try {
      if ("NEW".equals(tag)) {
        showDialog(DialogID.SELECT_DIFFICULTY_OPTION.ordinal());
      }
      else if ("RESET".equals(tag)) {
        showDialog(DialogID.SELECT_RESET_OPTION.ordinal());
      }
      else if ("SOLUTION".equals(tag)) {
        showDialog(DialogID.SELECT_SOLUTION_OPTION.ordinal());
      }
      else if ("HELP".equals(tag)) {
        showDialog(DialogID.SELECT_HELP_OPTION.ordinal());
      }
    }
    catch (Exception e) {
      handleException(e);
    }
  }

  private Spannable buildSpannable(int id1, int id2, float scale) {
    String choice = getResources().getString(id1);
    String description = getResources().getString(id2);
    Spannable spannable = new SpannableString(choice + '\n' + description);
    spannable.setSpan(new AbsoluteSizeSpan(Math.round(scale * 15)), 0, choice.length(),
                      Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
    spannable.setSpan(new AbsoluteSizeSpan(Math.round(scale * 8)),
                      choice.length() + 1, spannable.length(),
                      Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
    return spannable;
  }

  private String getHelpXMLAsString(int id) {
    InputStreamReader reader = null;
    StringWriter writer = null;
    try {
      reader = new InputStreamReader(getResources().openRawResource(id));
      writer = new StringWriter();
      char[] buffer = new char[1024];
      int len;
      while ((len = reader.read(buffer)) > 0) {
        writer.write(buffer, 0, len);
      }
    }
    catch (Exception ignored) {}
    finally {
      if (reader != null) {
        try {
          reader.close();
        }
        catch (Exception ignored) {}
      }
      if (writer != null) {
        try {
          writer.close();
        }
        catch (Exception ignored) {}
      }
    }
    if (writer != null) {
      return writer.toString();
    }
    return null;
  }

  private SpinnerAdapter createColorSchemeAdapter() {
    List<Map<String, Object>> data = new ArrayList<Map<String, Object>>();
    for (ColorScheme scheme: ColorScheme.getAllColorSchemes()) {
      Map<String, Object> map = new HashMap<String, Object>(2);
      map.put(ColorScheme.NAME_KEY, scheme.toString(this));
      map.put(ColorScheme.VALUE_KEY, scheme);
      data.add(map);
    }
    return new SimpleAdapter(this, data,
                              R.layout.spinner_item,
                              new String[] { ColorScheme.NAME_KEY },
                              new int[] { android.R.id.text1 });
  }

  private void setColorScheme(ColorScheme scheme) {
    try {
      if (ColorScheme.setColorScheme(scheme)) {
        refreshContent();
      }
    }
    catch (Exception e) {
      handleException(e);
    }
  }

  public void refreshContent() {
    try {
      TextView rateView = (TextView)findViewById(R.id.rate);
      rateView.setBackgroundColor(getBackgroundColor());
      rateView.setTextColor(getForegroundColor());

      getGridView().clearBitmapCache();
      getCellView().clearBitmapCache();
      getGridOverlayView().clearBitmapCache();
      getCellOverlayView().clearBitmapCache();
      View rootView = findViewById(R.id.rootView);
      rootView.setBackgroundColor(getBackgroundColor());
      TextView clockView = (TextView)findViewById(R.id.clockView);
      clockView.setBackgroundColor(getBackgroundColor());
      clockView.setTextColor(getForegroundColor());
      TextView infoHeader = (TextView)findViewById(R.id.infoHeader);
      infoHeader.setBackgroundColor(getBackgroundColor());
      infoHeader.setTextColor(getForegroundColor());
      infoHeader.setCompoundDrawablesWithIntrinsicBounds(getInfoDrawable(), null,
                                                         getArrowDrawable(), null);
      ImageView menuButton = (ImageView)findViewById(R.id.menuButton);
      menuButton.setImageDrawable(getMenuDrawable());
      rootView.invalidate();
    }
    catch (Exception e) {
      handleException(e);
    }
  }

  private Drawable getInfoDrawable() {
    SudokuApplication application = (SudokuApplication)getApplication();
    boolean showLightbulb;
    SudokuModel model = application.getSudokuModel();
    if (application.showBasicMethodsOnHeader()) {
      if (model.getNumberOfEmptyCells() > 0) {
        SudokuSolver solver = new SudokuSolver(model.getSudoku());
        showLightbulb = solver.suggestNext() != null;
      }
      else {
        showLightbulb = false;
      }
    }
    else {
      showLightbulb = false;
    }
    Drawable drawable;
    if (showLightbulb) {
      if (application.showErrorsOnHeader()) {
        if (application.showErrorsBeforeHighlightOnHeader()) {
          if (model.getNumberOfErrorsBeforeFirstHighlight() > 0) {
            drawable = new LayerDrawable(
              new Drawable[] {
                getLightbulbDrawable(),
                getError2Drawable()
              });
          }
          else if (model.getNumberOfErrors() > 0) {
            drawable = new LayerDrawable(
              new Drawable[] {
                getLightbulbDrawable(),
                getErrorDrawable()
              });
          }
          else {
            drawable = new LayerDrawable(
              new Drawable[] {
                getLightbulbDrawable(),
                getNoErrorDrawable()
              });
          }
        }
        else if (model.getNumberOfErrors() > 0) {
          drawable = new LayerDrawable(
            new Drawable[] {
              getLightbulbDrawable(),
              getErrorDrawable()
            });
        }
        else {
          drawable = new LayerDrawable(
            new Drawable[] {
              getLightbulbDrawable(),
              getNoErrorDrawable()
            });
        }
      }
      else if (application.showErrorsBeforeHighlightOnHeader()) {
        if (model.getNumberOfErrorsBeforeFirstHighlight() > 0) {
          drawable = new LayerDrawable(
            new Drawable[] {
              getLightbulbDrawable(),
              getError2Drawable()
            });
        }
        else {
          drawable = new LayerDrawable(
            new Drawable[] {
              getLightbulbDrawable(),
              getNoError2Drawable()
            });
        }
      }
      else {
        drawable = getLightbulbDrawable();
      }
    }
    else if (application.showErrorsOnHeader()) {
      if (application.showErrorsBeforeHighlightOnHeader()) {
        if (model.getNumberOfErrorsBeforeFirstHighlight() > 0) {
          drawable = new InsetDrawable(getError2Drawable(), -24, 0, 24, 0);
        }
        else if (model.getNumberOfErrors() > 0) {
          drawable = new InsetDrawable(getErrorDrawable(), -24, 0, 24, 0);
        }
        else {
          drawable = new InsetDrawable(getNoErrorDrawable(), -24, 0, 24, 0);
        }
      }
      else if (model.getNumberOfErrors() > 0) {
        drawable = new InsetDrawable(getErrorDrawable(), -24, 0, 24, 0);
      }
      else {
        drawable = new InsetDrawable(getNoErrorDrawable(), -24, 0, 24, 0);
      }
    }
    else if (application.showErrorsBeforeHighlightOnHeader()) {
      if (model.getNumberOfErrorsBeforeFirstHighlight() > 0) {
        drawable = new InsetDrawable(getError2Drawable(), -24, 0, 24, 0);
      }
      else {
        drawable = new InsetDrawable(getNoError2Drawable(), -24, 0, 24, 0);
      }
    }
    else {
      drawable = getEmptyDrawable();
    }
    if (model.getNumberOfEmptyCells() == 0) stopClock();
    return drawable;
  }

  private void handleException(final Exception e) {
    SudokuApplication app = (SudokuApplication)getApplication();
    app.handleException(this, e);
  }

  private void sendModelInfo(SudokuModel model) {
    String content;
    try {
      content =
        "Version: " +
        getPackageManager().getPackageInfo("info.jdavid.games.android.sudoku", 0).versionName +
        "\n\n";
    }
    catch (PackageManager.NameNotFoundException e) {
      content = "";
    }
    try {
      content += SudokuModelString.getString(model) + "\n\n";
    }
    catch (Exception ignored) {}
    content += SudokuModelString.getGrid(model) + "\n\n" +
               SudokuModelString.getUndos(model) + "\n\n" +
               SudokuModelString.getRedos(model) + "\n\n";
    Intent intent = new Intent(Intent.ACTION_SEND);
    intent.putExtra(Intent.EXTRA_EMAIL, new String[] {"sudoku@jdavid.info"});
    intent.putExtra(Intent.EXTRA_SUBJECT, "Sudoku Grid Information (" + UUID.randomUUID() + ')');
    intent.putExtra(Intent.EXTRA_TEXT, content);
    intent.setType("plain/text");
    startActivity(Intent.createChooser(intent, "Send Sudoku Grid Information"));
  }

  public class OnRootClickListener implements View.OnClickListener {

    public void onClick(View view) {
      consume();
    }

    private void consume() {
      getGridOverlayView().setSelectedIndex(-1);
    }

  }

  private static interface UpdateTask extends Runnable {

    public void run();

    public void run(boolean forceUpdate);

  }

  private class InvalidateListener extends InvalidateHandler implements SudokuModel.Listener {

    public InvalidateListener() {
      super(SudokuActivity.this,
            getGridView(), getCellView(), getCellOverlayView(), getGridOverlayView());
    }

    public void stateChanged() {
      sendEmptyMessage(0);
    }

  }

}

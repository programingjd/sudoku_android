package info.jdavid.games.android.sudoku.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Message;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import info.jdavid.games.android.Orientation;
import info.jdavid.games.android.sudoku.R;
import info.jdavid.games.android.sudoku.SudokuActivity;
import info.jdavid.games.sudoku.CellDigitState;
import info.jdavid.games.sudoku.Digit;
import info.jdavid.games.sudoku.SudokuModel;

public class CellOverlayView extends ViewGroup implements SudokuModel.Listener {

  private CellView _cellView = null;
  private GridView _gridView = null;
  private GridOverlayView _gridOverlayView = null;
  private Digit _oldDigit = null;
  private Digit _newDigit = null;

  private float _zoomFactor = 2f;
  private int _padding = 0;
  private int _inset = 0;

  private Paint _clearPaint = null;
  private Paint _overlayPaint = null;
  private TextPaint _textPaint = null;

  private Typeface _normal = null;
  private Typeface _bold = null;
  private Typeface _italic = null;
  private Typeface _boldItalic = null;

  private int _index = -1;
  private CellDigitState _state = CellDigitState.UNSET;
  private boolean _highlighted = false;

  private final Object _lock = new Object();

  private boolean _invalidated = false;

  private Runnable _task = new Runnable() {
    public void run() {
      boolean interrupted = false;
      while (!interrupted) {
        try {
          Thread.sleep(ViewConfiguration.getLongPressTimeout() * 2);
        }
        catch (InterruptedException ignored) {
          interrupted = true;
        }
        if (!interrupted) {
          _highlighted = !_highlighted;
          _invalidateHandler.sendEmptyMessage(0);
        }
      }
    }
  };

  private Thread _thread = null;

  private InvalidateHandler _invalidateHandler = null;

  public CellOverlayView(Context context) {
    super(context);
    init(context);
  }

  public CellOverlayView(Context context, AttributeSet attrSet) {
    super(context, attrSet);
    init(context);
  }

  public CellOverlayView(Context context, AttributeSet set, int defaultStyle) {
    super(context, set, defaultStyle);
    init(context);
  }

  boolean isHighlighted() {
    return _highlighted;
  }

  int getIndex() {
    return _index;
  }

  Digit getDigit() {
    if (_newDigit != null) {
      return _newDigit;
    }
    else {
      return _oldDigit;
    }
  }

  public void clearBitmapCache() {
    _clearPaint = null;
    _overlayPaint = null;
    _textPaint = null;
  }

  public void setIndex(int index) {
    _index = index;
    GridView gridView = getGridView();
    Digit digit = gridView.indexToDigit(index);
    CellDigitState state;
    boolean highlighted;
    if (digit == null) {
      state = CellDigitState.UNSET;
      highlighted = false;
    }
    else {
      state = gridView.indexToCellDigitState(index, digit);
      highlighted = gridView.indexToCellHighlight(index);
    }
    boolean modified = false;
    if (state != _state || highlighted != _highlighted) {
      _state = state;
      _highlighted = highlighted;
      modified = true;
    }
    if (_newDigit != digit) {
      _newDigit = digit;
      modified = true;
    }
    if (modified) {
      invalidate();
    }
  }

  boolean isWaitingForRedraw() {
    return _invalidated;
  }

  private void doInvalidate() {
    super.invalidate();
  }

  @Override
  public void invalidate() {
    _invalidated = true;
    super.invalidate();
  }

  @Override
  public void dispatchDraw(Canvas canvas) {
    if (_invalidated) {
      _invalidated = false;
    }
    super.dispatchDraw(canvas);
    synchronized (_lock) {
      if (_newDigit != _oldDigit) {
        if (_oldDigit != null) {
          clearOverlay(canvas, _oldDigit);
        }
        if (_newDigit != null) {
          drawOverlay(canvas, _newDigit);
        }
        _oldDigit = _newDigit;
      }
      else if (_newDigit != null) {
        drawOverlay(canvas, _newDigit);
      }
    }
  }

  @Override
  protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
    Point pt = getCellView().getDimension();
    setMeasuredDimension(pt.x, pt.y);
  }

  @Override
  protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
    CellView cellView = getCellView();
    if (cellView == null) {
      return;
    }
    cellView.layout(left, top, right, bottom);
  }

  protected void init(final Context context) {
    _padding = -context.getResources().getDimensionPixelOffset(R.dimen.threedp);
    _inset = context.getResources().getDimensionPixelOffset(R.dimen.fourdp);
    setDrawingCacheEnabled(false);
  }

  protected void drawOverlay(Canvas canvas, Digit digit) {
    GridView gridView = getGridView();
    CellView cellView = getCellView();
    SudokuActivity activity = getActivity();
    if (_overlayPaint == null) {
      _overlayPaint = new Paint();
      _overlayPaint.setAntiAlias(false);
      _overlayPaint.setDither(false);
      _overlayPaint.setColor(activity.getBorderColor());
      _overlayPaint.setAlpha(200);
    }
    if (_textPaint == null) {
      _textPaint = new TextPaint();
      _textPaint.setAntiAlias(true);
      _textPaint.setDither(true);
      _textPaint.setColor(activity.getForegroundColor());
      //_textPaint.setAlpha(200);
      _textPaint.setTypeface(Typeface.SERIF);
      _textPaint.setTextSize(activity.getSelectionTextSize());
      _textPaint.setTextAlign(Paint.Align.CENTER);
    }
    if (_highlighted || _state.getFontStyle() == Typeface.ITALIC) {
      if (_italic == null) {
        _italic = Typeface.create(Typeface.SERIF, Typeface.ITALIC);
      }
      _textPaint.setTypeface(_italic);
      _textPaint.setColor(activity.getForegroundColor());
    }
    else if (_state.getFontStyle() == Typeface.BOLD) {
      if (_bold == null) {
        _bold = Typeface.create(Typeface.SERIF, Typeface.BOLD);
      }
      _textPaint.setTypeface(_bold);
      _textPaint.setColor(activity.getSelectionColor());
    }
    else if (_state.getFontStyle() == Typeface.BOLD_ITALIC) {
      if (_boldItalic == null) {
        _boldItalic = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC);
      }
      _textPaint.setTypeface(_boldItalic);
      _textPaint.setColor(activity.getSelectionColor());
    }
    else if (_state.getFontStyle() == Typeface.NORMAL) {
      if (_normal == null) {
        _normal = Typeface.create(Typeface.SERIF, Typeface.NORMAL);
      }
      _textPaint.setTypeface(_normal);
      _textPaint.setColor(activity.getForegroundColor());
    }
    if (gridView == null || cellView == null) {
      return;
    }
    Rect rect = cellView.digitToRect(digit);
    int size = rect.width();
    //rect.inset(size/-3, size/-3);
    rect.inset(Math.round(-size/_zoomFactor), Math.round(-size/_zoomFactor));
    canvas.drawRect(rect, _overlayPaint);

    rect.inset(_inset, _inset);
    if (_highlighted) {
      _overlayPaint.setColor(activity.getHighlightColor());
      _overlayPaint.setAlpha(200);
    }
    else {
      _overlayPaint.setColor(activity.getBackgroundColor());
      _overlayPaint.setAlpha(200);
    }
    canvas.drawRect(rect, _overlayPaint);
    _overlayPaint.setColor(activity.getBorderColor());
    _overlayPaint.setAlpha(200);
    Paint.FontMetrics metrics = _textPaint.getFontMetrics();
    float offset = (metrics.ascent + metrics.descent) / 2f;
    /*
    canvas.drawText(String.valueOf(digit.ordinal() + 1),
                    (float)Math.ceil(rect.centerX()),
                    (float)Math.ceil(rect.centerY() - offset),
                    _textPaint);
    */
    Orientation orientation = getActivity().getOrientation();
    Path path = new Path();
    if (orientation == Orientation.PORTRAIT) {
      path.moveTo(rect.left, rect.centerY() - offset);
      path.rLineTo(rect.width(), 0);
    }
    else if (orientation == Orientation.LANDSCAPE_LEFT) {
      path.moveTo(rect.centerX() + offset, rect.top);
      path.rLineTo(0, rect.height());
    }
    else if (orientation == Orientation.LANDSCAPE_RIGHT) {
      path.moveTo(rect.centerX() - offset, rect.bottom);
      path.rLineTo(0, -rect.height());
    }
    canvas.drawTextOnPath(String.valueOf(digit.ordinal() + 1),
                          path, 0, 0,
                          _textPaint);
  }

  protected void clearOverlay(Canvas canvas, Digit digit) {
    if (_clearPaint == null) {
      _clearPaint = new Paint();
      _overlayPaint.setAntiAlias(false);
      _overlayPaint.setDither(false);
      _clearPaint.setColor(getActivity().getBackgroundColor());
      _clearPaint.setAlpha(0);
    }
    CellView cellView = getCellView();
    if (cellView == null) {
      return;
    }
    Rect rect = cellView.digitToRect(digit);
    int size = rect.width();
    rect.inset(Math.round(-size/_zoomFactor), Math.round(-size/_zoomFactor));
    canvas.drawRect(rect, _clearPaint);
  }

  protected CellView getCellView() {
    if (_cellView == null) {
      _cellView = ((SudokuActivity)getContext()).getCellView();
    }
    return _cellView;
  }

  protected GridView getGridView() {
    if (_gridView == null) {
      _gridView = ((SudokuActivity)getContext()).getGridView();
      _gridView.getModel().addListener(this);
    }
    return _gridView;
  }

  protected GridOverlayView getGridOverlayView() {
    if (_gridOverlayView == null) {
      _gridOverlayView = ((SudokuActivity)getContext()).getGridOverlayView();
    }
    return _gridOverlayView;
  }

  protected SudokuActivity getActivity() {
    return (SudokuActivity)getContext();
  }

  public boolean onTrackballEvent(MotionEvent e) {
    //if (!super.onTrackballEvent(e)) {
      //return false;
    //}
    return true;
  }

  public void interruptLongPressThread() {
    if (_thread != null) {
      if (!_thread.isInterrupted()) {
        _thread.interrupt();
      }
      try {
        _thread.join();
      }
      catch (InterruptedException ignored) {}
    }
  }

  public boolean onTouchEvent(MotionEvent e) {
    if (_index == -1) {
      interruptLongPressThread();
      return false;
    }
    if (_state == CellDigitState.ORIGINAL ||
        _state == CellDigitState.SOLVED) {
      interruptLongPressThread();
      return true;
    }
    if (_state == CellDigitState.SOLVED) {
      interruptLongPressThread();
      return true;
    }
    if (!super.onTouchEvent(e)) {
      if (_invalidateHandler == null) {
        _invalidateHandler = new InvalidateHandler();
      }
      CellView cellView = getCellView();
      if (cellView == null) {
        interruptLongPressThread();
        return false;
      }
      GridView gridView = getGridView();
      int x = Math.round(e.getX());
      int y = Math.round(e.getY());
      boolean changed;
      synchronized (_lock) {
        Digit digit = cellView.coordToDigit(x, y, _padding);
        if (gridView.indexToCellDigitState(_index, digit) == CellDigitState.INCORRECT) {
          return true;
        }
        _newDigit = digit;
        changed = _oldDigit != _newDigit;
      }
      invalidate();
      int action = e.getAction();
      //String s;
      switch (action) {
        case MotionEvent.ACTION_MOVE: {
          if (changed) {
            interruptLongPressThread();
            _thread = new Thread(_task);
            _thread.start();
          }
          //s = "Move";
          break;
        }
        case MotionEvent.ACTION_DOWN: {
          interruptLongPressThread();
          _thread = new Thread(_task);
          _thread.start();
          //s = "Down";
          break;
        }
        case MotionEvent.ACTION_UP: {
          interruptLongPressThread();
          SudokuModel model = gridView.getModel();
          if (model.isCellHighlighted(_index)) {
            if (!_highlighted) {
              model.removeCellHighlight(_index);
            }
          }
          else {
            if (_highlighted) {
              model.highlightCell(_index);
            }
          }
          model.setCellDigitState(_index, _newDigit, CellDigitState.SET);
          //s = "Up";
          break;
        }
        default: {
          //s = "Other";
          break;
        }
      }
    }
    return true;
  }

  public void stateChanged() {
    _oldDigit = null;
  }

  private class InvalidateHandler extends Handler {

    public InvalidateHandler() {
      super(getActivity().getMainLooper());
    }

    @Override
    public void handleMessage(Message message) {
      doInvalidate();
      getGridOverlayView().invalidate();
    }

  }

}

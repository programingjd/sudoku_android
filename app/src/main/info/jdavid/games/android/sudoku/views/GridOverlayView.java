package info.jdavid.games.android.sudoku.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import info.jdavid.games.android.Orientation;
import info.jdavid.games.android.sudoku.R;
import info.jdavid.games.android.sudoku.SudokuActivity;
import info.jdavid.games.android.sudoku.SudokuApplication;
import info.jdavid.games.sudoku.CellDigitState;
import info.jdavid.games.sudoku.Digit;
import info.jdavid.games.sudoku.SudokuModel;

public class GridOverlayView extends ViewGroup implements SudokuModel.Listener {

  private GridView _gridView = null;
  private CellOverlayView _cellOverlayView = null;
  private CellView _cellView = null;
  private int _oldIdx = -1;
  private int _newIdx = -1;

  private float _zoomFactor = 2f;
  private int _padding = 0;
  private int _inset = 0;
  private int _headerHeight = 0;

  private Paint _clearPaint = null;
  private Paint _overlayPaint = null;
  private TextPaint _digitPaint = null;

  private final Object _lock = new Object();

  public GridOverlayView(Context context) {
    super(context);
    init(context);
  }

  public GridOverlayView(Context context, AttributeSet attrSet) {
    super(context, attrSet);
    init(context);
  }

  public GridOverlayView(Context context, AttributeSet set, int defaultStyle) {
    super(context, set, defaultStyle);
    init(context);
  }

  public void clearBitmapCache() {
    _clearPaint = null;
    _overlayPaint = null;
    _digitPaint = null;
  }

  public int getSelectedIndex() {
    return _newIdx;
  }

  public void setSelectedIndex(int index) {
    _newIdx = index;
    getCellView().invalidate();
    invalidate();
  }

  @Override
  public void dispatchDraw(Canvas canvas) {
    super.dispatchDraw(canvas);
    synchronized (_lock) {
      if (_newIdx != _oldIdx) {
        if (_oldIdx != -1) {
          clearOverlay(canvas, _oldIdx);
        }
        if (_newIdx != -1) {
          drawOverlay(canvas, _newIdx);
        }
        _oldIdx = _newIdx;
        getCellOverlayView().setIndex(_newIdx);        
      }
      else if (_newIdx != -1) {
        drawOverlay(canvas, _newIdx);
      }
    }
  }

  @Override
  protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
    Point pt = getGridView().getDimension();
    setMeasuredDimension(pt.x, pt.y + _headerHeight);
  }

  @Override
  protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
    GridView gridView = getGridView();
    if (gridView == null) {
      return;
    }
    View header = findViewById(R.id.infoHeader);
    gridView.layout(left, top + _headerHeight, right, bottom);
    header.layout(left, top, right, top + _headerHeight);
  }

  protected void init(Context context) {
    _padding = -context.getResources().getDimensionPixelOffset(R.dimen.threedp);
    _inset = context.getResources().getDimensionPixelOffset(R.dimen.fourdp);
    _headerHeight = context.getResources().getDimensionPixelOffset(R.dimen.header_height);
    setDrawingCacheEnabled(false);
  }

  protected void drawOverlay(Canvas canvas, int index) {
    GridView gridView = getGridView();
    CellOverlayView cellOverlayView = getCellOverlayView();
    SudokuActivity activity = getActivity();
    if (_overlayPaint == null) {
      _overlayPaint = new Paint();
      _overlayPaint.setAntiAlias(false);
      _overlayPaint.setDither(false);
    }
    if (_digitPaint == null) {
      _digitPaint = new TextPaint();
      _digitPaint.setAntiAlias(true);
      _digitPaint.setDither(true);
      _digitPaint.setColor(activity.getForegroundColor());
      //_digitPaint.setAlpha(200);
      _digitPaint.setTypeface(Typeface.SERIF);
      _digitPaint.setTextSize(activity.getSelectionTextSize());
      _digitPaint.setTextAlign(Paint.Align.CENTER);
    }
    if (gridView == null) {
      return;
    }
    Rect rect = gridView.indexToRect(index);
    rect.offset(0, _headerHeight);
    int size = rect.width();
    //rect.inset(size/-3, size/-3);
    rect.inset(Math.round(-size/_zoomFactor), Math.round(-size/_zoomFactor));
    canvas.drawRect(rect, _overlayPaint);
    rect.inset(_inset, _inset);
    boolean highlighted;
    Digit digit;
    if (!cellOverlayView.isWaitingForRedraw() && cellOverlayView.getIndex() == index) {
      highlighted = cellOverlayView.isHighlighted();
      digit = cellOverlayView.getDigit();
    }
    else if (index == -1) {
      highlighted = false;
      digit = null;
    }
    else {
      highlighted = getModel().isCellHighlighted(index);
      digit = gridView.indexToDigit(index);
    }
    if (highlighted) {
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
    if (digit != null) {
      Typeface normal;
      Typeface bold;
      Typeface italic;
      Typeface boldItalic;
      CellDigitState state = gridView.indexToCellDigitState(index, digit);
      if (highlighted || state.getFontStyle() == Typeface.ITALIC) {
        italic = Typeface.create(Typeface.SERIF, Typeface.ITALIC);
        _digitPaint.setTypeface(italic);
        _digitPaint.setColor(activity.getForegroundColor());
      }
      else if (state.getFontStyle() == Typeface.BOLD) {
        bold = Typeface.create(Typeface.SERIF, Typeface.BOLD);
        _digitPaint.setTypeface(bold);
        _digitPaint.setColor(activity.getSelectionColor());
      }
      else if (state.getFontStyle() == Typeface.BOLD_ITALIC) {
        boldItalic = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC);
        _digitPaint.setTypeface(boldItalic);
        _digitPaint.setColor(activity.getSelectionColor());
      }
      else if (state.getFontStyle() == Typeface.NORMAL) {
        normal = Typeface.create(Typeface.SERIF, Typeface.NORMAL);
        _digitPaint.setTypeface(normal);
        _digitPaint.setColor(activity.getForegroundColor());
      }
      Paint.FontMetrics metrics = _digitPaint.getFontMetrics();
      float offset = (metrics.ascent + metrics.descent) / 2f;
      /*canvas.drawText(String.valueOf(digit.ordinal() + 1),
                      (float)Math.ceil(rect.centerX()),
                      (float)Math.ceil(rect.centerY() - offset),
                      _digitPaint);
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
                            _digitPaint);       
    }
  }

  protected void clearOverlay(Canvas canvas, int index) {
    if (_clearPaint == null) {
      _clearPaint = new Paint();
      _overlayPaint.setAntiAlias(false);
      _overlayPaint.setDither(false);      
      _clearPaint.setColor(Color.MAGENTA);
      _clearPaint.setAlpha(0);
    }
    GridView gridView = getGridView();
    if (gridView == null) {
      return;
    }
    Rect rect = gridView.indexToRect(index);
    rect.offset(0, _headerHeight);
    int size = rect.width();
    rect.inset(Math.round(-size/_zoomFactor), Math.round(-size/_zoomFactor));
    canvas.drawRect(rect, _clearPaint);
    getCellOverlayView().setIndex(-1);
  }

  protected GridView getGridView() {
    if (_gridView == null) {
      _gridView = ((SudokuActivity)getContext()).getGridView();
      _gridView.getModel().addListener(this);
    }
    return _gridView;
  }

  protected CellOverlayView getCellOverlayView() {
    if (_cellOverlayView == null) {
      _cellOverlayView = ((SudokuActivity)getContext()).getCellOverlayView();
    }
    return _cellOverlayView;
  }

  protected CellView getCellView() {
    if (_cellView == null) {
      _cellView = ((SudokuActivity)getContext()).getCellView();
    }
    return _cellView;
  }

  protected SudokuActivity getActivity() {
    return (SudokuActivity)getContext();
  }

  public SudokuModel getModel() {
    return ((SudokuApplication)getActivity().getApplication()).getSudokuModel();
  }

  @Override
  public boolean onTouchEvent(MotionEvent e) {
    if (!super.onTouchEvent(e)) {
      GridView gridView = getGridView();
      if (gridView == null) {
        return false;
      }
      int x = Math.round(e.getX());
      int y = Math.round(e.getY()) - _headerHeight;
      synchronized (_lock) {
        _newIdx = gridView.coordToIndex(x, y, _padding);
        getCellView().invalidate();
      }
      invalidate();
    }
    return true;
  }

  public void stateChanged() {
    _oldIdx = -1;
  }

}

package info.jdavid.games.android.sudoku.views;

import java.util.Arrays;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;
import info.jdavid.games.android.Orientation;
import info.jdavid.games.android.sudoku.R;
import info.jdavid.games.android.sudoku.SudokuActivity;
import info.jdavid.games.sudoku.CellDigitState;
import info.jdavid.games.sudoku.Digit;
import info.jdavid.games.sudoku.SudokuModel;

public class CellView extends View implements SudokuModel.Listener {

  private LinearLayout _frameView = null;
  private GridOverlayView _gridOverlayView = null;

  private Paint _paint = null;
  private Paint _strikePaint = null;
  private TextPaint _digitPaint = null;
  //private Paint _highlightStroke = null;
  private Bitmap _bitmap1 = null;
  private int _padding = 0;
  private int _inset = 0;
  private int _offset = 0;

  public CellView(Context context) {
    super(context);
    init(context);
  }

  public CellView(Context context, AttributeSet attrSet) {
    super(context, attrSet);
    init(context);
  }

  public CellView(Context context, AttributeSet set, int defaultStyle) {
    super(context, set, defaultStyle);
    init(context);
  }

  protected void init(Context context) {
    _padding = context.getResources().getDimensionPixelOffset(R.dimen.twodp);
    _inset = context.getResources().getDimensionPixelOffset(R.dimen.threedp);
    SudokuActivity activity = getActivity();
    _offset = activity.getBoxBorderWidth() * 3 - activity.getCellBorderWidth() * 6;
  }

  public Digit coordToDigit(int x, int y) {
    return coordToDigit(x, y, 0);
  }

  public Digit coordToDigit(int x, int y, int padding) {
    for (Digit cur: Digit.getAllDigits()) {
      Rect rect = digitToRect(cur);
      rect.inset(padding, padding);
      if (rect.contains(x, y)) {
        return cur;
      }
    }
    return null;
  }

  public Rect digitToRect(Digit digit) {
    SudokuActivity activity = getActivity();
    int ord = digit.ordinal();

    int padding = _padding;

    int nbGridBorders = 1;
    int nbCellBorders = ord * 3 + 3;

    int left = nbGridBorders * activity.getGridBorderWidth() +
               nbCellBorders * activity.getCellBorderWidth() +
               ord * activity.getCellSize();
    left += activity.getGridPaddingLeft() + _offset;

    int right = left + activity.getCellSize();

    int top = activity.getGridBorderWidth() +
              3 * activity.getCellBorderWidth();
    top += activity.getLinePadding();

    int bottom = top + activity.getCellSize();

    left += padding;
    right -= padding;
    top += padding;
    bottom -= padding;

    return new Rect(left, top, right, bottom);
  }

  public void clearBitmapCache() {
    _bitmap1 = null;
    _paint = null;
    _strikePaint = null;
    _digitPaint = null;
  }

  @Override
  protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
    Point pt = getDimension();
    setMeasuredDimension(pt.x, pt.y);
  }

  Point getDimension() {
    SudokuActivity activity = getActivity();
    /*
    int size1 = activity.getGridPaddingLeft() + activity.getGridPaddingRight() +
                activity.getGridBorderWidth() * 2 +
                activity.getCellBorderWidth() * 30 + activity.getCellSize() * 9;*/
    int size1 = activity.getGridPaddingLeft() + activity.getGridPaddingRight() +
                activity.getGridBorderWidth() * 2 +
                activity.getBoxBorderWidth() * 6 +
                activity.getCellBorderWidth() * 18 +
                activity.getCellSize() * 9;    
    int size2 = activity.getLinePadding() * 2 +
                //activity.getGridPaddingTop() + activity.getGridPaddingBottom() +
                activity.getGridBorderWidth() * 2 +
                activity.getCellBorderWidth() * 6 + activity.getCellSize();
    return new Point(size1, size2);
  }

  @Override
  protected void onDraw(Canvas canvas) {
    super.onDraw(canvas);
    int selectedIndex = getGridOverlayView().getSelectedIndex();
    SudokuActivity activity = getActivity();
    if (_paint == null) {
      _paint = new Paint();
      _paint.setAntiAlias(false);
      _paint.setDither(false);
      _paint.setColor(activity.getBackgroundColor());
    }
    int size1 = activity.getGridBorderWidth() * 2 +
                activity.getCellBorderWidth() * 30 +
                activity.getCellSize() * 9;
    int size2 = activity.getGridBorderWidth() * 2 +
                activity.getCellBorderWidth() * 6 +
                activity.getCellSize();
    if (_bitmap1 == null) {
      int[] all = new int[size1*size2];
      int[] line1 = new int[size1];
      int[] line2 = new int[size1];
      int backgroundColor = activity.getBackgroundColor();
      //Arrays.fill(all, backgroundColor);
      Arrays.fill(line1, backgroundColor);
      int borderColor = activity.getBorderColor();
      Arrays.fill(line2, borderColor);

      int x = 0;
      for (int i=0; i<activity.getGridBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }
      for (int i=0; i<(activity.getCellBorderWidth() * 3); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<(activity.getCellBorderWidth() * 3); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<(activity.getCellBorderWidth() * 3); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<(activity.getCellBorderWidth() * 3); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<(activity.getCellBorderWidth() * 3); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<(activity.getCellBorderWidth() * 3); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<(activity.getCellBorderWidth() * 3); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<(activity.getCellBorderWidth() * 3); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<(activity.getCellBorderWidth() * 3); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<(activity.getCellBorderWidth() * 3); ++i) {
        line1[x++] = borderColor;
      }
      for (int i=0; i<activity.getGridBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }

      int y = 0;
      for (int j=0; j<activity.getGridBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size1, size1);
      }
      for (int j=0; j<(activity.getCellBorderWidth() * 3); ++j) {
        System.arraycopy(line2, 0, all, y++ * size1, size1);
      }
      for (int j=0; j<activity.getCellSize(); ++j) {
        System.arraycopy(line1, 0, all, y++ * size1, size1);
      }
      for (int j=0; j<(activity.getCellBorderWidth() * 3); ++j) {
        System.arraycopy(line2, 0, all, y++ * size1, size1);
      }
      for (int j=0; j<activity.getGridBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size1, size1);
      }

      _bitmap1 = Bitmap.createBitmap(size1, size2, Bitmap.Config.RGB_565);
      _bitmap1.setPixels(all, 0, size1, 0, 0, size1, size2);
    }
    if (selectedIndex == -1) {
      canvas.drawRect(new Rect(0, 0, size1, size2), _paint);
    }
    else {
      canvas.drawBitmap(_bitmap1,
                        activity.getGridPaddingLeft() + _offset,
                        activity.getLinePadding(),
                        _paint);
    }
    if (selectedIndex != -1) {
      if (_digitPaint == null) {
        _digitPaint = new TextPaint();
        _digitPaint.setColor(activity.getForegroundColor());
        _digitPaint.setAntiAlias(true);
        _digitPaint.setDither(true);
        _digitPaint.setTypeface(Typeface.SERIF);
        _digitPaint.setTextSize(activity.getTextSize());
        _digitPaint.setTextAlign(Paint.Align.CENTER);
      }
      SudokuModel model = getActivity().getGridView().getModel();
      Orientation orientation = getActivity().getOrientation();
      for (Digit digit: Digit.getAllDigits()) {
        Rect rect = digitToRect(digit);
        Paint.FontMetrics metrics = _digitPaint.getFontMetrics();
        float offset = (metrics.ascent + metrics.descent) / 2f;
        /*
        canvas.drawText(String.valueOf(digit.ordinal() + 1),
                        (float)Math.ceil(rect.centerX()),
                        (float)Math.ceil(rect.centerY() - offset),
                        _digitPaint);
        */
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
        CellDigitState state = model.getCellDigitState(selectedIndex, digit);
        if (state == CellDigitState.INCORRECT) {
          if (_strikePaint == null) {
            _strikePaint = new Paint();
            _strikePaint.setColor(activity.getBorderColor());
            _strikePaint.setAlpha(127);
            _strikePaint.setAntiAlias(false);
            _strikePaint.setDither(false);
            _strikePaint.setStrokeWidth(2);
            _strikePaint.setStrokeCap(Paint.Cap.ROUND);
          }
          int inset = _inset;
          canvas.drawLine(rect.left + inset, rect.top + inset,
                          rect.right - inset, rect.bottom - inset,
                          _strikePaint);
          canvas.drawLine(rect.right - inset, rect.top + inset,
                          rect.left + inset, rect.bottom - inset,
                          _strikePaint);
        }
      }
    }
    else {
      canvas.drawRect(new Rect(0, 0, size1, size2), _paint);        
    }
  }

  public void stateChanged() {
  }

  protected LinearLayout getFrameView() {
    if (_frameView == null) {
      _frameView = getActivity().getFrameView();
    }
    return _frameView;
  }

  protected GridOverlayView getGridOverlayView() {
    if (_gridOverlayView == null) {
      _gridOverlayView = getActivity().getGridOverlayView();
    }
    return _gridOverlayView;
  }

  protected SudokuActivity getActivity() {
    return (SudokuActivity)getContext();
  }

}

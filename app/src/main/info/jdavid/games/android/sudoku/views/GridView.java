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
import info.jdavid.games.android.Orientation;
import info.jdavid.games.android.sudoku.R;
import info.jdavid.games.android.sudoku.SudokuActivity;
import info.jdavid.games.android.sudoku.SudokuApplication;
import info.jdavid.games.sudoku.CellDigitState;
import info.jdavid.games.sudoku.Digit;
import info.jdavid.games.sudoku.SudokuModel;

public class GridView extends View implements SudokuModel.Listener {

  private Paint _paint = null;
  private Paint _highlightPaint = null;
  private TextPaint _digitPaint = null;

  private int _padding = 0;
  private int _inset = 0;

  Bitmap _bitmap = null;

  public GridView(Context context) {
    super(context);
    init(context);
  }

  public GridView(Context context, AttributeSet attrSet) {
    super(context, attrSet);
    init(context);
  }

  public GridView(Context context, AttributeSet set, int defaultStyle) {
    super(context, set, defaultStyle);
    init(context);
  }

  public SudokuModel getModel() {
    return ((SudokuApplication)((SudokuActivity)getContext()).getApplication()).getSudokuModel();
  }

  protected void initSizes() {

  }

  protected void init(Context context) {
    _padding = context.getResources().getDimensionPixelOffset(R.dimen.twodp);
    _inset = context.getResources().getDimensionPixelOffset(R.dimen.twodp);
    initSizes();
  }

  public Digit indexToDigit(int index) {
    if (index == -1) {
      return null;
    }
    return getModel().getCellSetDigit(index);
  }

  public CellDigitState indexToCellDigitState(int index, Digit digit) {
    if (index == -1) {
      return CellDigitState.UNSET;
    }
    return getModel().getCellDigitState(index, digit);
  }

  public boolean indexToCellHighlight(int index) {
    return index != -1 && getModel().isCellHighlighted(index);
  }

  public Rect indexToRect(int index) {
    SudokuActivity activity = getActivity();
    int row = index / 9;
    int col = index % 9;

    int padding = _padding;

    int nbGridBorders = 1;
    int nbBoxBorders = col / 3 * 2 + 1;
    int nbCellBorders = col * 2 + 1;

    int left = nbGridBorders * activity.getGridBorderWidth() +
               nbBoxBorders * activity.getBoxBorderWidth() +
               nbCellBorders * activity.getCellBorderWidth() +
               col * activity.getCellSize();
    left += activity.getGridPaddingLeft();

    int right = left + activity.getCellSize();

    nbBoxBorders = row / 3 * 2 + 1;
    nbCellBorders = row * 2 + 1;

    int top = nbGridBorders * activity.getGridBorderWidth() +
               nbBoxBorders * activity.getBoxBorderWidth() +
               nbCellBorders * activity.getCellBorderWidth() +
               row * activity.getCellSize();
    top += activity.getGridPaddingTop();

    int bottom = top +activity. getCellSize();

    left += padding;
    right -= padding;
    top += padding;
    bottom -= padding;

    return new Rect(left, top, right, bottom);
  }

  public int coordToIndex(int x, int y) {
    return coordToIndex(x, y, 0);
  }

  public int coordToIndex(int x, int y, int padding) {
    int col = -1;
    for (int i=0; i<9; ++i) {
      Rect rect = indexToRect(i);
      rect.inset(padding, padding);
      if (rect.contains(x, rect.top + 1)) {
        col = i;
      }
    }
    if (col == -1) {
      return -1;
    }
    int row = -1;
    for (int i=0; i<9; ++i) {
      Rect rect = indexToRect(i * 9);
      rect.inset(padding, padding);
      if (rect.contains(rect.left + 1, y)) {
        row = i;
      }
    }
    if (row == -1) {
      return -1;
    }
    return row * 9 + col;
  }

  public void clearBitmapCache() {
    _bitmap = null;
    _paint = null;
    _highlightPaint = null;
    _digitPaint = null;
  }  

  @Override
  protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
    Point pt = getDimension();
    setMeasuredDimension(pt.x, pt.y);
  }

  Point getDimension() {
    SudokuActivity activity = getActivity();
    int size1 = activity.getGridPaddingLeft() + activity.getGridPaddingRight() +
                activity.getGridBorderWidth() * 2 +
                activity.getBoxBorderWidth() * 6 +
                activity.getCellBorderWidth() * 18 +
                activity.getCellSize() * 9;
    int size2 = activity.getGridPaddingTop() + activity.getGridPaddingBottom() +
                activity.getGridBorderWidth() * 2 +
                activity.getBoxBorderWidth() * 6 +
                activity.getCellBorderWidth() * 18 +
                activity.getCellSize() * 9;
    return new Point(size1, size2);
  }

  @Override
  protected void onDraw(Canvas canvas) {
    super.onDraw(canvas);
    SudokuActivity activity = getActivity();
    if (_paint == null) {
      _paint = new Paint();
      _paint.setAntiAlias(false);
      _paint.setDither(false);
      _paint.setColor(activity.getBackgroundColor());
    }
    if (_bitmap == null) {
      int size = activity.getCellSize() * 9 +
                 (activity.getCellBorderWidth() * 9 +
                  activity.getBoxBorderWidth() * 3 +
                  activity.getGridBorderWidth()) * 2;
      int[] all = new int[size*size];
      int[] line1 = new int[size];
      int[] line2 = new int[size];
      //Arrays.fill(all, _backgroundColor);
      Arrays.fill(line1, activity.getBackgroundColor());
      Arrays.fill(line2, activity.getBorderColor());

      int borderColor = activity.getBorderColor();
      int x = 0;
      for (int i=0; i<activity.getGridBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }
      for (int i=0; i<activity.getBoxBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }
      for (int i=0; i<activity.getCellBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<(activity.getCellBorderWidth() * 2); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<(activity.getCellBorderWidth() * 2); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<activity.getCellBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }
      for (int i=0; i<activity.getBoxBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }
      for (int i=0; i<activity.getBoxBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }
      for (int i=0; i<activity.getCellBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<(activity.getCellBorderWidth() * 2); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<(activity.getCellBorderWidth() * 2); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<activity.getCellBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }
      for (int i=0; i<activity.getBoxBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }
      for (int i=0; i<activity.getBoxBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }
      for (int i=0; i<activity.getCellBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<(activity.getCellBorderWidth() * 2); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<(activity.getCellBorderWidth() * 2); ++i) {
        line1[x++] = borderColor;
      }
      x += activity.getCellSize();
      for (int i=0; i<activity.getCellBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }
      for (int i=0; i<activity.getBoxBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }
      for (int i=0; i<activity.getGridBorderWidth(); ++i) {
        line1[x++] = borderColor;
      }

      int y = 0;
      for (int j=0; j<activity.getGridBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getBoxBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellSize(); ++j) {
        System.arraycopy(line1, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellSize(); ++j) {
        System.arraycopy(line1, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellSize(); ++j) {
        System.arraycopy(line1, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getBoxBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getBoxBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellSize(); ++j) {
        System.arraycopy(line1, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellSize(); ++j) {
        System.arraycopy(line1, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellSize(); ++j) {
        System.arraycopy(line1, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getBoxBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getBoxBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellSize(); ++j) {
        System.arraycopy(line1, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellSize(); ++j) {
        System.arraycopy(line1, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellSize(); ++j) {
        System.arraycopy(line1, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getCellBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getBoxBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }
      for (int j=0; j<activity.getGridBorderWidth(); ++j) {
        System.arraycopy(line2, 0, all, y++ * size, size);
      }

      _bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565);
      _bitmap.setPixels(all, 0, size, 0, 0, size, size);
    }
    canvas.drawBitmap(_bitmap,
                      activity.getGridPaddingLeft(),
                      activity.getGridPaddingTop(),
                      _paint);

    if (_digitPaint == null) {
      _digitPaint = new TextPaint();
      _digitPaint.setColor(activity.getForegroundColor());
      _digitPaint.setAntiAlias(true);
      _digitPaint.setDither(true);
      _digitPaint.setTextSize(activity.getTextSize());
      _digitPaint.setTextAlign(Paint.Align.CENTER);
    }
    if (_highlightPaint == null) {
      _highlightPaint = new Paint();
      _highlightPaint.setAntiAlias(false);
      _highlightPaint.setDither(false);
      _highlightPaint.setColor(activity.getHighlightColor());
    }
    Orientation orientation = getActivity().getOrientation();
    Typeface normal = null;
    Typeface bold = null;
    Typeface italic = null;
    Typeface boldItalic = null;
    for (int i=0; i<81; ++i) {
      Digit digit = indexToDigit(i);
      if (digit != null) {
        Rect rect = indexToRect(i);
        boolean highlighted = indexToCellHighlight(i);
        if (highlighted) {
          Rect inset = new Rect(rect);
          inset.inset(-_inset, -_inset);
          canvas.drawRect(inset, _highlightPaint);
        }
        CellDigitState state = indexToCellDigitState(i, digit);
        if (highlighted || state.getFontStyle() == Typeface.ITALIC) {
          if (italic == null) {
            italic = Typeface.create(Typeface.SERIF, Typeface.ITALIC);
          }
          _digitPaint.setTypeface(italic);
          _digitPaint.setColor(activity.getForegroundColor());
        }
        else if (state.getFontStyle() == Typeface.BOLD) {
          if (bold == null) {
            bold = Typeface.create(Typeface.SERIF, Typeface.BOLD);
          }
          _digitPaint.setTypeface(bold);
          _digitPaint.setColor(activity.getSelectionColor());
        }
        else if (state.getFontStyle() == Typeface.BOLD_ITALIC) {
          if (boldItalic == null) {
            boldItalic = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC);
          }
          _digitPaint.setTypeface(boldItalic);
          _digitPaint.setColor(activity.getSelectionColor());
        }
        else if (state.getFontStyle() == Typeface.NORMAL) {
          if (normal == null) {
            normal = Typeface.create(Typeface.SERIF, Typeface.NORMAL);
          }
          _digitPaint.setTypeface(normal);
          _digitPaint.setColor(activity.getForegroundColor());
        }
        /*
        _digitPaint.setShader(new LinearGradient(rect.centerX(), rect.top + 5,
                                            rect.centerX(), rect.bottom - 5,
                                            Color.WHITE, Color.DKGRAY, Shader.TileMode.CLAMP));
        */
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
      }
    }
  }

  public void stateChanged() {
  }

  protected SudokuActivity getActivity() {
    return (SudokuActivity)getContext();
  }

}

package info.jdavid.games.android.sudoku;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;
import info.jdavid.games.sudoku.SudokuModel;
import info.jdavid.games.sudoku.SudokuSolver;

public class SudokuInfoActivity extends Activity {

  private GestureDetector _flingDetector = null;
  private boolean _pausedByInfo = false;

  @Override
  public void onCreate(Bundle bundle) {
    super.onCreate(bundle);
    setTheme(android.R.style.Theme_Black_NoTitleBar_Fullscreen);
    requestWindowFeature(Window.FEATURE_NO_TITLE);
    setContentView(R.layout.main_info);

    View view = findViewById(R.id.infoHeader);
    view.setOnClickListener(new View.OnClickListener() {
      public void onClick(View view) {
        _pausedByInfo = true;
        finish();
      }
    });

    final SudokuApplication app = (SudokuApplication)getApplication();

    final CheckBox viewErrorsBeforeHighlightOnHeader =
      (CheckBox)findViewById(R.id.show_errors_before_highlights_on_header);
    viewErrorsBeforeHighlightOnHeader.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
      public void onCheckedChanged(CompoundButton btn, boolean checked) {
        app.setShowErrorsBeforeHighlightOnHeader(checked);
      }
    });

    final CheckBox viewErrorsOnHeader =
      (CheckBox)findViewById(R.id.show_errors_on_header);
    viewErrorsOnHeader.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
      public void onCheckedChanged(CompoundButton btn, boolean checked) {
        app.setShowErrorsOnHeader(checked);
      }
    });

    final CheckBox viewBasicMethodsOnHeader =
      (CheckBox)findViewById(R.id.show_basic_methods_on_header);
    viewBasicMethodsOnHeader.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
      public void onCheckedChanged(CompoundButton btn, boolean checked) {
        app.setShowBasicMethodsOnHeader(checked);
      }
    });

    final CheckBox lockOrientation =
      (CheckBox)findViewById(R.id.lock_orientation);
    viewBasicMethodsOnHeader.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
      public void onCheckedChanged(CompoundButton btn, boolean checked) {
        app.setLockOrientation(checked);
      }
    });

    if (_flingDetector == null) {
      _flingDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
          if (Math.abs(velocityX) > Math.abs(velocityY)) {
            float velocityThreshold = 50 * getResources().getDisplayMetrics().scaledDensity;
            if (velocityX > velocityThreshold) {
              _pausedByInfo = true;
              finish();
              return true;
            }
          }
          return false;
        }
      });
    }
  }

  @Override
  public void onResume() {
    super.onResume();
    try {
      final SudokuApplication app = (SudokuApplication)getApplication();
      final SudokuModel model = app.getSudokuModel();

      ColorScheme colorScheme = ColorScheme.getCurrentColorScheme();
      int backgroundColor = colorScheme.getColor(this, ColorScheme.ColorCategory.GRID_BACKGROUND);
      int foregroundColor = colorScheme.getColor(this, ColorScheme.ColorCategory.GRID_FOREGROUND);
      findViewById(R.id.infoTable).setBackgroundColor(backgroundColor);

      Drawable arrowDrawable =
        colorScheme.getDrawable(this, ColorScheme.ImageCategory.ARROW_LEFT);

      TextView view = (TextView)findViewById(R.id.infoHeader);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
      view.setCompoundDrawablesWithIntrinsicBounds(arrowDrawable, null, null, null);

      view = (TextView)findViewById(R.id.difficulty_index_label);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
      view = (TextView)findViewById(R.id.difficulty_index_value);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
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

      view = (TextView)findViewById(R.id.difficulty_label);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
      view = (TextView)findViewById(R.id.difficulty_value);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
      view.setText(String.valueOf(model.getDifficulty()));

      view = (TextView)findViewById(R.id.predefined_label);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
      view = (TextView)findViewById(R.id.predefined_value);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
      view.setText(String.valueOf(model.getNumberOfPredefinedCells()));

      view = (TextView)findViewById(R.id.highlights_label);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
      view = (TextView)findViewById(R.id.highlights_value);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
      view.setText(String.valueOf(model.getNumberOfHighlightedCells()));

      view = (TextView)findViewById(R.id.errors_before_highlights_label1);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
      view = (TextView)findViewById(R.id.errors_before_highlights_label2);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
      view = (TextView)findViewById(R.id.errors_before_highllights_value);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
      view.setText(String.valueOf(model.getNumberOfErrorsBeforeFirstHighlight()));

      view = (TextView)findViewById(R.id.errors_label);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
      view = (TextView)findViewById(R.id.errors_value);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
      view.setText(R.string.show);
      view.setOnClickListener(new View.OnClickListener() {
        public void onClick(View view) {
          ((TextView)view).setText(String.valueOf(model.getNumberOfErrors()));
        }
      });

      view = (TextView)findViewById(R.id.basic_methods_label1);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
      view = (TextView)findViewById(R.id.basic_methods_label2);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);
      view = (TextView)findViewById(R.id.basic_methods_value);
      view.setBackgroundColor(backgroundColor);
      view.setTextColor(foregroundColor);

      boolean value = false;
      if (model.getNumberOfEmptyCells() > 0) {
        SudokuSolver solver = new SudokuSolver(model.getSudoku());
        value = solver.suggestNext() != null;
      }
      if (value) {
        view.setText(R.string.yes);
      }
      else {
        view.setText(R.string.no);
      }

      CheckBox viewErrorsBeforeHighlightOnHeader =
        (CheckBox)findViewById(R.id.show_errors_before_highlights_on_header);
      viewErrorsBeforeHighlightOnHeader.setBackgroundColor(backgroundColor);
      viewErrorsBeforeHighlightOnHeader.setTextColor(foregroundColor);
      viewErrorsBeforeHighlightOnHeader.setChecked(app.showErrorsBeforeHighlightOnHeader());

      CheckBox viewErrorsOnHeader =
        (CheckBox)findViewById(R.id.show_errors_on_header);
      viewErrorsOnHeader.setBackgroundColor(backgroundColor);
      viewErrorsOnHeader.setTextColor(foregroundColor);
      viewErrorsOnHeader.setChecked(app.showErrorsOnHeader());

      CheckBox viewBasicMethodsOnHeader =
        (CheckBox)findViewById(R.id.show_basic_methods_on_header);
      viewBasicMethodsOnHeader.setBackgroundColor(backgroundColor);
      viewBasicMethodsOnHeader.setTextColor(foregroundColor);
      viewBasicMethodsOnHeader.setChecked(app.showBasicMethodsOnHeader());

      CheckBox lockOrientation =
        (CheckBox)findViewById(R.id.lock_orientation);
      viewBasicMethodsOnHeader.setBackgroundColor(backgroundColor);
      viewBasicMethodsOnHeader.setTextColor(foregroundColor);
      viewBasicMethodsOnHeader.setChecked(app.lockOrientation());
    }
    catch (Exception e) {
      handleException(e);
    }
  }

  @Override
  public void onPause() {
    if (!_pausedByInfo) {
      try {
        ((SudokuApplication)getApplication()).save();
      }
      catch (Exception e) {
        handleException(e);
      }
    }
    else {
      _pausedByInfo = false;
    }
    super.onPause();
  }

  @Override
  public boolean onTouchEvent(MotionEvent e) {
    return _flingDetector.onTouchEvent(e) || super.onTouchEvent(e);
  }

  //@Override
  public void onBackPressed() {
    _pausedByInfo = true;
    // can't call super.onBackPressed() because it doesn't exist on sdk 1.6
    //super.onBackPressed();
    finish();
  }

  @Override
  public boolean onSearchRequested() {
    return false;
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
    return super.onKeyDown(keyCode, event);
  }

  private void handleException(final Exception e) {
    SudokuApplication app = (SudokuApplication)getApplication();
    app.handleException(this, e);
  }

}

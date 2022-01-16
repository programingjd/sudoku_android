package info.jdavid.games.android.sudoku;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import info.jdavid.games.sudoku.SudokuModel;

public class SudokuMenuActivity extends Activity {

  private boolean _pausedByMenu = false;

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.main_menu);
  }

  @Override
  public void onResume() {
    super.onResume();
    SudokuApplication app = (SudokuApplication)getApplication();
    SudokuModel model = app.getSudokuModel();
    OnMenuListener listener = new OnMenuListener();
    ImageView viewIco;
    TextView viewBtn;
    if (model.undoAvailable()) {
      viewIco = (ImageView)findViewById(R.id.undoIco);
      viewIco.setEnabled(true);
      viewIco.setAlpha(255);
      viewIco.setOnClickListener(listener);
      //viewIco.setOnLongClickListener(listener);
      viewBtn = (TextView)findViewById(R.id.undoBtn);
      viewBtn.setEnabled(true);
      viewBtn.setTextColor(getResources().getColor(R.color.menu_foreground));
      viewBtn.setOnClickListener(listener);
      //viewBtn.setOnLongClickListener(listener);
    }
    else {
      viewIco = (ImageView)findViewById(R.id.undoIco);
      viewIco.setEnabled(false);
      viewIco.setAlpha(91);
      viewBtn = (TextView)findViewById(R.id.undoBtn);
      viewBtn.setEnabled(false);
      viewBtn.setTextColor(getResources().getColor(R.color.menu_disabled));
    }
    if (model.redoAvailable()) {
      viewIco = (ImageView)findViewById(R.id.redoIco);
      viewIco.setEnabled(true);
      viewIco.setAlpha(255);
      viewIco.setOnClickListener(listener);
      //viewIco.setOnLongClickListener(listener);
      viewBtn = (TextView)findViewById(R.id.redoBtn);
      viewBtn.setEnabled(true);
      viewBtn.setTextColor(getResources().getColor(R.color.menu_foreground));
      viewBtn.setOnClickListener(listener);
      //viewBtn.setOnLongClickListener(listener);
    }
    else {
      viewIco = (ImageView)findViewById(R.id.redoIco);
      viewIco.setEnabled(false);
      viewIco.setAlpha(91);
      viewBtn = (TextView)findViewById(R.id.redoBtn);
      viewBtn.setEnabled(false);
      viewBtn.setTextColor(getResources().getColor(R.color.menu_disabled));
    }
    viewIco = (ImageView)findViewById(R.id.resetIco);
    viewIco.setOnClickListener(listener);
    viewIco.setOnLongClickListener(listener);
    viewBtn = (TextView)findViewById(R.id.resetBtn);
    viewBtn.setOnClickListener(listener);
    viewBtn.setOnLongClickListener(listener);
    viewIco = (ImageView)findViewById(R.id.generateIco);
    viewIco.setOnClickListener(listener);
    viewIco.setOnLongClickListener(listener);
    viewBtn = (TextView)findViewById(R.id.generateBtn);
    viewBtn.setOnClickListener(listener);
    viewBtn.setOnLongClickListener(listener);
    viewIco = (ImageView)findViewById(R.id.solutionIco);
    viewIco.setOnClickListener(listener);
    viewIco.setOnLongClickListener(listener);
    viewBtn = (TextView)findViewById(R.id.solutionBtn);
    viewBtn.setOnClickListener(listener);
    viewBtn.setOnLongClickListener(listener);
    viewIco = (ImageView)findViewById(R.id.helpIco);
    viewIco.setOnClickListener(listener);
    viewIco.setOnLongClickListener(listener);
    viewBtn = (TextView)findViewById(R.id.helpBtn);
    viewBtn.setOnClickListener(listener);
    viewBtn.setOnLongClickListener(listener);
  }

  @Override
  public void onPause() {
    View view;
    view = findViewById(R.id.undoIco);
    view.setOnClickListener(null);
    view.setOnLongClickListener(null);
    view = findViewById(R.id.undoBtn);
    view.setOnClickListener(null);
    view.setOnLongClickListener(null);
    view = findViewById(R.id.redoIco);
    view.setOnClickListener(null);
    view.setOnLongClickListener(null);
    view = findViewById(R.id.redoBtn);
    view.setOnClickListener(null);
    view.setOnLongClickListener(null);
    view = findViewById(R.id.resetIco);
    view.setOnClickListener(null);
    view.setOnLongClickListener(null);
    view = findViewById(R.id.resetBtn);
    view.setOnClickListener(null);
    view.setOnLongClickListener(null);
    view = findViewById(R.id.generateIco);
    view.setOnClickListener(null);
    view.setOnLongClickListener(null);
    view = findViewById(R.id.generateBtn);
    view.setOnClickListener(null);
    view.setOnLongClickListener(null);
    view = findViewById(R.id.solutionIco);
    view.setOnClickListener(null);
    view.setOnLongClickListener(null);
    view = findViewById(R.id.solutionBtn);
    view.setOnClickListener(null);
    view.setOnLongClickListener(null);
    view = findViewById(R.id.helpIco);
    view.setOnClickListener(null);
    view.setOnLongClickListener(null);
    view = findViewById(R.id.helpBtn);
    view.setOnClickListener(null);
    view.setOnLongClickListener(null);
    if (!_pausedByMenu) {
      try {
        ((SudokuApplication)getApplication()).save();
      }
      catch (Exception e) {
        handleException(e);
      }
    }
    else {
      _pausedByMenu = false;
    }
    super.onPause();
  }

  //@Override
  public void onBackPressed() {
    _pausedByMenu = true;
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

  @Override
  public boolean onCreateOptionsMenu(Menu menu) {
    super.onCreateOptionsMenu(menu);
    return true;
  }

  @Override
  public boolean onPrepareOptionsMenu(Menu menu) {
    super.onPrepareOptionsMenu(menu);
    _pausedByMenu = true;
    finish();
    return false;
  }

  private void handleException(final Exception e) {
    SudokuApplication app = (SudokuApplication)getApplication();
    app.handleException(this, e);
  }

  public interface OnClickListener extends View.OnClickListener,
                                           View.OnLongClickListener {
  }

  private class OnMenuListener implements OnClickListener {

    public void onClick(View view) {
      _pausedByMenu = true;
      finish();
      ((SudokuApplication)getApplication()).menuClicked(view.getTag().toString());
    }

    public boolean onLongClick(View view) {
      _pausedByMenu = true;
      finish();
      ((SudokuApplication)getApplication()).menuLongClicked(view.getTag().toString());
      return true;
    }

  }

}

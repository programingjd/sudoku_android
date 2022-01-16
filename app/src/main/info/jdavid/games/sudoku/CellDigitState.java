package info.jdavid.games.sudoku;

import android.graphics.Typeface;

public enum CellDigitState {
  
  ORIGINAL(Typeface.BOLD),        // Set by the initial sudoku definition
  SOLVED,                         // Set by the solver at the user's request
  SET,                            // Set by the user
  UNSET,                          // Not set
  INCORRECT;                      // Known as being incorrect

  private int _style = Typeface.NORMAL;

  private CellDigitState() {
  }

  private CellDigitState(int style) {
    _style = style;
  }

  public int getFontStyle() {
    return _style;
  }  

}

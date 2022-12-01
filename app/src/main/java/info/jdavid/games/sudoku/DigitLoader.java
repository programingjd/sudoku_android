package info.jdavid.games.sudoku;

import java.util.Map;

public class DigitLoader implements SudokuLoader {

  private Sudoku _sudoku = null;

  public void load(Map<Integer, Digit> digits) {
    Sudoku sudoku = new Sudoku();
    for (int l=0; l<9; ++l) {
      sudoku._hlines[l] = sudoku.newHLine(l);
      sudoku._vlines[l] = sudoku.newVLine(l);
      sudoku._boxes[l] = sudoku.newBox(l);
    }
    Sudoku.CellIterator i = sudoku.iterator();
    int idx = -1;
    while (i.hasNext()) {
      i.setNext(digits.get(++idx));
    }    
    _sudoku = sudoku;
  }

  public Sudoku getSudoku() {
    return _sudoku;
  }

}

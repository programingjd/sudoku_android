package info.jdavid.games.sudoku;

public class ModelLoader implements SudokuLoader {

  private Sudoku _sudoku = null;

  public void load(SudokuModel model) {
    Sudoku sudoku = new Sudoku();
    for (int l=0; l<9; ++l) {
      sudoku._hlines[l] = sudoku.newHLine(l);
      sudoku._vlines[l] = sudoku.newVLine(l);
      sudoku._boxes[l] = sudoku.newBox(l);
    }
    Sudoku.CellIterator i = sudoku.iterator();
    int idx = -1;
    while (i.hasNext()) {
      i.setNext(model.getCellSetDigit(++idx));
    }
    _sudoku = sudoku;
  }

  public Sudoku getSudoku() {
    return _sudoku;
  }

}

package info.jdavid.games.sudoku;

import java.io.IOException;
import java.io.InputStream;

public class StreamLoader implements SudokuLoader {

  private Sudoku _sudoku = null;

  public void load(InputStream stream, int index) {
    Sudoku sudoku = new Sudoku();
    try {
      if (stream.skip(41 * index) != (41 * index)) {
        throw new IOException();
      }
      byte[] buffer = new byte[41];
      if (stream.read(buffer) != 41) {
        throw new IOException();
      }
      for (int l=0; l<9; ++l) {
        sudoku._hlines[l] = sudoku.newHLine(l);
        sudoku._vlines[l] = sudoku.newVLine(l);
        sudoku._boxes[l] = sudoku.newBox(l);
      }
      Sudoku.CellIterator i = sudoku.iterator();
      int k = 0;
      while (i.hasNext()) {
        int b = buffer[++k/2] & 0xff;
        Digit digit;
        if (k%2 == 0) {
          byte nibble1 = (byte)(b / 16);
          digit = Digit.getFromOrd(nibble1 - 1);
        }
        else {
          byte nibble2 = (byte)(b % 16);
          digit = Digit.getFromOrd(nibble2 - 1);
        }
        i.setNext(digit);
      }
    }
    catch (Exception e) {
      sudoku = null;
    }
    _sudoku = sudoku;
  }

  public Sudoku getSudoku() {
    return _sudoku;
  }

}

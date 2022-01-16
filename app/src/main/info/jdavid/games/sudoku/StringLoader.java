package info.jdavid.games.sudoku;

import java.io.StringReader;

public class StringLoader implements SudokuLoader {

  private Sudoku _sudoku = null;

  public void load(String str) {
    Sudoku sudoku = new Sudoku();
    try {
      //FileInputStream input = new FileInputStream(file);
      StringReader input = new StringReader(str); 
      try {
        for (int l=0; l<9; ++l) {
          sudoku._hlines[l] = sudoku.newHLine(l);
          sudoku._vlines[l] = sudoku.newVLine(l);
          sudoku._boxes[l] = sudoku.newBox(l);
        }

        Sudoku.CellIterator i = sudoku.iterator();
        while (i.hasNext()) {
          int b = input.read();
          if (b == 13 || b == 10) {  // skip \n and \r
            continue;
          }
          i.setNext(Digit.getFromOrd(b-49));
        }
        sudoku.print();
      }
      finally {
        input.close();
      }
    }
    catch (Exception e) {
      System.out.println("Failed to load definition from file");
      e.printStackTrace();
      sudoku = null;
    }
    _sudoku = sudoku;
  }

  public Sudoku getSudoku() {
    return _sudoku;
  }

  public static void main(String[] args) {
    StringLoader loader = new StringLoader();
    loader.load("649735821352198467817264935573681249928457613164923758436819572291576384785342196");
    loader.getSudoku().print();
    SudokuSolver solver = new SudokuSolver(loader);
    SudokuSolver.SolvedCell solved = solver.suggestNext();
    System.out.println("index: " + solved.getIndex() + ", value: " + solved.getValue());
  }

}

package info.jdavid.games.sudoku;

import java.io.Serializable;
import java.util.Collection;

public interface SudokuModel extends Serializable {

  public Sudoku getSudoku();

  public void addListener(Listener listener);

  public void removeListener(Listener listener);

  public Collection<Listener> getListeners();

  public void clearListeners();

  public DifficultyLevel getDifficultyLevel();

  public int getDifficulty();

  public int getNumberOfErrors();

  public int getNumberOfErrorsBeforeFirstHighlight();
  
  public int getNumberOfEmptyCells();

  public int getNumberOfPredefinedCells();

  public int getNumberOfHighlightedCells();

  public CellDigitState getCellDigitState(int cellIndex, Digit digit);

  public void setCellDigitState(int cellIndex, Digit digit, CellDigitState state);

  public void reset(int index);

  public int resetToFirstMistake();

  public int resetToLastHighlight();

  public boolean hasHighlights();  

  public void solve(int index);

  public boolean isCellHighlighted(int cellIndex);

  public void highlightCell(int cellIndex);

  public void removeCellHighlight(int cellIndex);

  public boolean isCellDigitSet(int cellIndex);

  public Digit getCellSetDigit(int cellIndex);

  public Digit getCellSolvedDigit(int cellIndex);

  public boolean undoAvailable();

  public SudokuAction undo();

  public boolean redoAvailable();

  public SudokuAction redo();

  public static interface Listener {

    public void stateChanged();

  }

}

package info.jdavid.games.sudoku;

import java.io.Serializable;

public interface SudokuAction extends Serializable {

  public void restore(SudokuModel model);

  public String getDescription();

  public static interface SudokuModelImplAction extends SudokuAction {

    public SudokuModelImpl.Cell[] getCells();

  }

  public static class GenericAction implements SudokuModelImplAction {

    private static final long serialVersionUID = 1L;

    private String _description;
    private SudokuModelImpl.Cell[] _cells;

    public GenericAction(SudokuModelImpl.Cell[] cells) {
      this(cells, "?");
    }

    public GenericAction(SudokuModelImpl.Cell[] cells, String description) {
      _cells = cells;
      _description = description;
    }

    public String getDescription() {
      return _description;
    }

    public SudokuModelImpl.Cell[] getCells() {
      return _cells;
    }

    public void restore(SudokuModel model) {
      SudokuModelImpl m = (SudokuModelImpl)model;
      m.setCells(_cells);
    }

  }

  public static interface NoDigitChange extends SudokuModelImplAction {
  }

  public static interface Highlight extends SudokuModelImplAction {

    public int getIndex();

  }

  public static interface RemoveHighlight extends SudokuModelImplAction {

    public int getIndex();

  }

  public static class GenericActionWithHighlightAction extends GenericAction
                                                       implements Highlight {

    private static final long serialVersionUID = 1L;

    private int _index;

    public GenericActionWithHighlightAction(SudokuModelImpl.Cell[] cells, int cellIndex) {
      super(cells);
      _index = cellIndex;
    }

    public GenericActionWithHighlightAction(SudokuModelImpl.Cell[] cells,
                                            String description, int cellIndex) {
      super(cells, description);
      _index = cellIndex;
    }

    public int getIndex() {
      return _index;
    }

  }

  public static class GenericActionWithRemoveHighlightAction extends GenericAction
                                                             implements RemoveHighlight {

    private static final long serialVersionUID = 1L;

    private int _index;

    public GenericActionWithRemoveHighlightAction(SudokuModelImpl.Cell[] cells, int cellIndex) {
      super(cells);
      _index = cellIndex;
    }

    public GenericActionWithRemoveHighlightAction(SudokuModelImpl.Cell[] cells,
                                                  String description, int cellIndex) {
      super(cells, description);
      _index = cellIndex;
    }

    public int getIndex() {
      return _index;
    }

  }

  public static class RemoveHighlightAction extends GenericAction
                                            implements RemoveHighlight, NoDigitChange {

    private static final long serialVersionUID = 1L;

    private int _index;

    public RemoveHighlightAction(SudokuModelImpl.Cell[] cells, int cellIndex) {
      super(cells, cellIndex + ":REM_HL");
      _index = cellIndex;
    }

    public int getIndex() {
      return _index;
    }

  }

  public static class HighlightAction extends GenericAction implements Highlight, NoDigitChange {

    private static final long serialVersionUID = 1L;

    private int _index;

    public HighlightAction(SudokuModelImpl.Cell[] cells, int cellIndex) {
      super(cells, cellIndex + ":HL");
      _index = cellIndex;
    }

    public int getIndex() {
      return _index;
    }

  }

  public static class SetIncorrectAction extends GenericAction implements NoDigitChange {

    private static final long serialVersionUID = 1L;

    private int _index;

    public SetIncorrectAction(SudokuModelImpl.Cell[] cells, int cellIndex) {
      super(cells, cellIndex + ":WRONG");
      _index = cellIndex;
    }

    public int getIndex() {
      return _index;
    }

  }

}

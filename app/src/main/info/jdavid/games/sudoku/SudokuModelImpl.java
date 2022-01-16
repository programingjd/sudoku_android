package info.jdavid.games.sudoku;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.io.Serializable;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

public class SudokuModelImpl implements SudokuModel {

  private static final long serialVersionUID = 1L;

  private Cell[] _cells;

  private DifficultyLevel _difficultyLevel = DifficultyLevel.CASUAL;
  private Integer _difficulty = 0;

  LinkedList<SudokuAction> _undoActions = new LinkedList<SudokuAction>();
  LinkedList<SudokuAction> _redoActions = new LinkedList<SudokuAction>();

  private transient Collection<WeakReference<Listener>> _listeners = null;

  public SudokuModelImpl() {
    _cells = new Cell[81];
    for (int i=0; i<81; ++i) {
      _cells[i] = newCell((Digit)null);
    }
    _undoActions.addLast(new SudokuAction.GenericAction(clone(_cells), "INIT"));
  }

  public SudokuModelImpl(DifficultyLevel difficultyLevel, SudokuSolver.SolverResult result) {
    Sudoku initial = result.getInitialSudoku();
    Sudoku solved = result.getSolvedSudoku();
    _difficulty = result.getDifficulty();
    _difficultyLevel = difficultyLevel;
    _cells = new Cell[81];
    for (int i=0; i<81; ++i) {
      Digit solvedDigit = solved.getDigit(i);
      Digit digit = initial.getDigit(i);
      if (digit == null) {
        _cells[i] = newCell(solvedDigit);
      }
      else {
        _cells[i] = newCell(solvedDigit, digit);
      }
    }
    _undoActions.addLast(new SudokuAction.GenericAction(clone(_cells), "INIT"));
  }

  public Sudoku getSudoku() {
    Sudoku sudoku = new Sudoku();
    for (int l=0; l<9; ++l) {
      sudoku._hlines[l] = sudoku.newHLine(l);
      sudoku._vlines[l] = sudoku.newVLine(l);
      sudoku._boxes[l] = sudoku.newBox(l);
    }
    Sudoku.CellIterator i = sudoku.iterator();
    int idx = -1;
    while (i.hasNext()) {
      i.setNext(_cells[++idx].getSetDigit());
    }
    return sudoku;
  }

  public void addListener(Listener listener) {
    if (_listeners == null) {
      _listeners = new LinkedList<WeakReference<Listener>>();
    }
    _listeners.add(new WeakReference<Listener>(listener));
    listener.stateChanged();
  }

  public void removeListener(Listener listener) {
    if (_listeners == null) {
      _listeners = new LinkedList<WeakReference<Listener>>();
    }
    Iterator<WeakReference<Listener>> i = _listeners.iterator();
    while (i.hasNext()) {
      WeakReference<Listener> ref = i.next();
      Listener cur = ref.get();
      if (cur == null || cur == listener) {
        i.remove();
      }
    }
  }

  public Collection<Listener> getListeners() {
    if (_listeners == null) {
      _listeners = new LinkedList<WeakReference<Listener>>();
    }
    LinkedList<Listener> listeners = new LinkedList<Listener>();
    Iterator<WeakReference<Listener>> i = _listeners.iterator();
    while (i.hasNext()) {
      WeakReference<Listener> ref = i.next();
      Listener cur = ref.get();
      if (cur == null) {
        i.remove();
      }
      else {
        listeners.add(cur);
      }
    }
    return listeners;
  }

  public void clearListeners() {
    if (_listeners != null) {
      _listeners.clear();
    }
  }

  protected void fireEvent() {
    if (_listeners != null) {
      Iterator<WeakReference<Listener>> i = _listeners.iterator();
      while (i.hasNext()) {
        WeakReference<Listener> ref = i.next();
        Listener listener = ref.get();
        if (listener == null) {
          i.remove();
        }
        else {
          listener.stateChanged();
        }
      }
    }
  }

  public int getDifficulty() {
    return _difficulty;
  }

  public DifficultyLevel getDifficultyLevel() {
    return _difficultyLevel;
  }

  public int getNumberOfErrors() {
    int n = 0;
    for (int i=0; i<81; ++i) {
      if (isIncorrect(i)) {
        ++n;
      }
    }
    return n;
  }

  public int getNumberOfEmptyCells() {
    int n = 0;
    for (int i=0; i<81; ++i) {
      if (getCellSetDigit(i) == null) {
        ++n;
      }
    }
    return n;
  }

  public int getNumberOfPredefinedCells() {
    int n = 0;
    for (int i=0; i<81; ++i) {
      Cell cell = _cells[i];
      if (cell.getState(cell.getSolvedDigit()) == CellDigitState.ORIGINAL) {
        ++n;
      }
    }
    return n;
  }

  public int getNumberOfHighlightedCells() {
    int n = 0;
    for (int i=0; i<81; ++i) {
      if (isCellHighlighted(i)) {
        ++n;
      }
    }
    return n;
  }

  public boolean isIncorrect(int cellIndex) {
    return _cells[cellIndex].isIncorrect();
  }

  public boolean hasHighlights() {
    for (Cell cell: _cells) {
      if (cell.isHighlighted()) {
        return true;
      }
    }
    return false;
  }

  public boolean isCellHighlighted(int cellIndex) {
    return _cells[cellIndex].isHighlighted();
  }

  public void highlightCell(int cellIndex) {
    if (cellIndex == -1) {
      return;
    }
    if (doHighlight(cellIndex)) {
      if (isCellDigitSet(cellIndex)) {
        getUndoActions().addLast(new SudokuAction.HighlightAction(clone(_cells), cellIndex));
        getRedoActions().clear();
        fireEvent();
      }
    }
  }

  public void removeCellHighlight(int cellIndex) {
    if (cellIndex == -1) {
      return;
    }
    if (doRemoveHighlight(cellIndex)) {
      getUndoActions().addLast(new SudokuAction.RemoveHighlightAction(clone(_cells), cellIndex));
      getRedoActions().clear();
      fireEvent();
    }
  }

  private boolean doHighlight(int cellIndex) {
    return _cells[cellIndex].highlight();
  }

  private boolean doRemoveHighlight(int cellIndex) {
    return _cells[cellIndex].removeHighlight();
  }

  public CellDigitState getCellDigitState(int cellIndex, Digit digit) {
    return _cells[cellIndex].getState(digit);
  }

  public void setCellDigitState(int cellIndex, Digit digit, CellDigitState state) {
    boolean highlighted = isCellHighlighted(cellIndex);
    boolean wasUnset = digit != null && !isCellDigitSet(cellIndex);
    if (doSetCellDigitState(cellIndex, digit, state)) {
      if (highlighted && !isCellHighlighted(cellIndex)) {
        getUndoActions().addLast(new SudokuAction.GenericActionWithRemoveHighlightAction(
          clone(_cells), cellIndex + "[" + digit + "]:REM_HL+" + stateToString(state), cellIndex));
      }
      else {
        if (state == CellDigitState.SET && wasUnset && highlighted) {
          getUndoActions().addLast(new SudokuAction.GenericActionWithHighlightAction(
            clone(_cells), cellIndex + "[" + digit + "]:HL+" + stateToString(state), cellIndex));          
        }
        else {
          getUndoActions().addLast(new SudokuAction.GenericAction(clone(_cells),
                                                                  cellIndex + "[" + digit + "]:" +
                                                                  stateToString(state)));
        }
      }
      getRedoActions().clear();
      fireEvent();
    }
  }

  private boolean doSetCellDigitState(int cellIndex, Digit digit, CellDigitState state) {
    return _cells[cellIndex].setState(digit, state);
  }

  public void reset(int index) {
    boolean modified = false;
    if (index == -1) {
      for (int i=0; i<81; ++i) {
        Digit setDigit = getCellSetDigit(i);
        if (setDigit == null || getCellDigitState(i, setDigit) != CellDigitState.ORIGINAL) {
          for (Digit digit: Digit.getAllDigits()) {
            if (doSetCellDigitState(i, digit, CellDigitState.UNSET)) {
              modified = true;
            }
          }
        }
        if (doRemoveHighlight(i)) {
          modified = true;
        }
      }
    }
    else {
      Digit setDigit = getCellSetDigit(index);
      if (setDigit == null || getCellDigitState(index, setDigit) != CellDigitState.ORIGINAL) {
        for (Digit digit: Digit.getAllDigits()) {
          if (doSetCellDigitState(index, digit, CellDigitState.UNSET)) {
            modified = true;
          }
        }
      }
      if (doRemoveHighlight(index)) {
        modified = true;
      }
    }
    if (modified) {
      getUndoActions().addLast(new SudokuAction.GenericAction(clone(_cells), index + ":RESET"));
      getRedoActions().clear();
      fireEvent();
    }
  }

  public void solve(int index) {
    boolean modified = false;
    if (index == -1) {
      for (int i=0; i<81; ++i) {
        Digit digit = getCellSolvedDigit(i);
        CellDigitState state = getCellDigitState(i, digit);
        if (state != CellDigitState.ORIGINAL && state != CellDigitState.SOLVED) {
          if (doSetCellDigitState(i, digit, CellDigitState.SOLVED)) {
            modified = true;
          }
          if (doRemoveHighlight(i)) {
            modified = true;
          }
        }
      }
    }
    else {
      Digit digit = getCellSolvedDigit(index);
      CellDigitState state = getCellDigitState(index, digit);
      if (state != CellDigitState.ORIGINAL && state != CellDigitState.SOLVED) {
        if (doSetCellDigitState(index, digit, CellDigitState.SOLVED)) {
          modified = true;
        }
        if (doRemoveHighlight(index)) {
          modified = true;
        }
      }
    }
    if (modified) {
      getUndoActions().addLast(new SudokuAction.GenericAction(clone(_cells), index + ":SOLVE"));
      getRedoActions().clear();
      fireEvent();
    }
  }

  public int resetToFirstMistake() {
    LinkedList<Integer> mistakes = new LinkedList<Integer>();
    for (int i=0; i<81; ++i) {
      Cell cell = _cells[i];
      if (cell.isIncorrect()) {
        mistakes.add(i);
      }
    }
    if (mistakes.isEmpty()) {
      return -1;
    }
    LinkedList<SudokuAction> undos = getUndoActions();
    ListIterator<SudokuAction> i = undos.listIterator(undos.size()-1);
    int index = -1;
    SudokuAction.SudokuModelImplAction action = null;
    while (i.hasPrevious()) {
      action = (SudokuAction.SudokuModelImplAction)i.previous();
      if (action instanceof SudokuAction.NoDigitChange) {
        continue;
      }
      Cell[] cells = action.getCells();
      boolean cont = false;
      Iterator<Integer> j = mistakes.iterator();
      while (j.hasNext()) {
        int mistakeIndex = j.next();
        if (cells[mistakeIndex].isIncorrect()) {
          cont = true;
          continue;
        }
        index = mistakeIndex;
        j.remove();
      }
      if (cont) {
        continue;
      }
      for (int k=0; k<81; ++k) {
        Cell cell = cells[k];
        if (cell.isIncorrect()) {
          mistakes.add(k);
        }
      }
      if (mistakes.isEmpty()) {
        break;
      }
    }
    if (action == null || index == -1) {
      throw new RuntimeException("Could not find a state without error.");
    }
    if (action != getUndoActions().getLast()) {
      while (undo() != action) {}
    }
    i = getRedoActions().listIterator();
    while ((action = (SudokuAction.SudokuModelImplAction)i.next())
              instanceof SudokuAction.NoDigitChange) {}
    Digit digit = action.getCells()[index].getSetDigit();
    if (digit != null && getCellSolvedDigit(index) != digit) {
      setCellDigitState(index, digit, CellDigitState.INCORRECT);
    }
    return index;
  }

  public int resetToLastHighlight() {
    LinkedList<SudokuAction> undos = getUndoActions();
    ListIterator<SudokuAction> i = undos.listIterator(undos.size());
    Collection<Integer> removed = new HashSet<Integer>();
    SudokuAction.SudokuModelImplAction action = null;
    int index = -1;
    while (i.hasPrevious()) {
      action = (SudokuAction.SudokuModelImplAction)i.previous();
      if (action instanceof SudokuAction.RemoveHighlight) {
        SudokuAction.RemoveHighlight rhAction = (SudokuAction.RemoveHighlight)action;
        removed.add(rhAction.getIndex());
      }
      else if (action instanceof SudokuAction.Highlight) {
        SudokuAction.Highlight hAction = (SudokuAction.Highlight)action;
        int idx = hAction.getIndex();
        if (!removed.remove(index)) {
          index = idx;
          break;
          /*
          setCells(hAction.getCells());
          getUndoActions().add(new SudokuAction.ResetToLastHighlightAction(clone(_cells), index));
          getRedoActions().clear();
          return index;
          */
        }
      }
    }
    if (action == null || index == -1) {
      return -1;
    }
    Digit digit = getCellSetDigit(index);
    if (action != getUndoActions().getLast()) {
      while (undo() != action) {}
    }
    undo();
    if (digit != null) {
      setCellDigitState(index, digit, CellDigitState.INCORRECT);
    }
    else {
      getRedoActions().clear();
    }
    return index;
  }

  public int getNumberOfErrorsBeforeFirstHighlight() {
    LinkedList<SudokuAction> undos = getUndoActions();
    ListIterator<SudokuAction> j = undos.listIterator();
    List<SudokuAction.Highlight> highlightActions =
      new LinkedList<SudokuAction.Highlight>();
    while (j.hasNext()) {
      SudokuAction action = j.next();
      if (action instanceof SudokuAction.Highlight) {
        highlightActions.add((SudokuAction.Highlight)action);
      }
      else if (action instanceof SudokuAction.RemoveHighlight) {
        ListIterator<SudokuAction.Highlight> k =
          highlightActions.listIterator(highlightActions.size());
        int index = ((SudokuAction.RemoveHighlight)action).getIndex();
        while (k.hasPrevious()) {
          SudokuAction.Highlight cur = k.previous();
          if (cur.getIndex() == index) {
            k.remove();
          }
        }
      }
    }
    if (highlightActions.isEmpty()) {
      return getNumberOfErrors();
    }
    else {
      SudokuAction.Highlight action = highlightActions.iterator().next();
      int index = action.getIndex();
      Cell[] cells = action.getCells();
      int n = 0;
      for (int i=0; i<81; ++i) {
        if (i == index) {
          continue;
        }
        if (cells[i].isIncorrect()) {
          ++n;
        }
      }
      return n;
    }
  }

  public boolean isCellDigitSet(int cellIndex) {
    return _cells[cellIndex].isSet();
  }

  public Digit getCellSetDigit(int cellIndex) {
    return _cells[cellIndex].getSetDigit();
  }

  public Digit getCellSolvedDigit(int cellIndex) {
    return _cells[cellIndex].getSolvedDigit();
  }

  public boolean undoAvailable() {
    return getUndoActions().size() > 1;
  }

  public boolean redoAvailable() {
    return getRedoActions().size() > 0;
  }

  public SudokuAction undo() {
    getRedoActions().addFirst(getUndoActions().removeLast());
    SudokuAction action = getUndoActions().getLast();
    action.restore(this);
    return action;
  }

  public SudokuAction redo() {
    getUndoActions().addLast(getRedoActions().removeFirst());
    SudokuAction action = getUndoActions().getLast();
    action.restore(this);
    return action;
  }

  LinkedList<SudokuAction> getUndoActions() {
    // keep in case people are restoring an old grid. 
    if (_undoActions == null) {
      _undoActions = new LinkedList<SudokuAction>();
    }
    if (_undoActions.isEmpty()) {
      _undoActions.addLast(new SudokuAction.GenericAction(clone(_cells), "INIT"));
    }
    return _undoActions;
  }

  LinkedList<SudokuAction> getRedoActions() {
    /*
    if (_redoActions == null) {
      _redoActions = new LinkedList<SudokuAction>();
    }
    */
    return _redoActions;
  }

  void setCell(int index, Cell cell) {
    _cells[index] = cell;
    fireEvent();
  }

  void setCells(Cell[] cells) {
    _cells = clone(cells);
    fireEvent();
  }

  protected static Cell clone(Cell cell) {
    return newCell(cell);
  }

  protected static Cell[] clone(Cell[] cells) {
    Cell[] clone = new Cell[cells.length];
    for (int i=0; i<cells.length; ++i) {
      clone[i] = newCell(cells[i]);
    }
    return clone;
  }

  protected static String stateToString(CellDigitState state) {
    switch (state) {
      case ORIGINAL:
        return "DEF";
      case SOLVED:
        return "SOL";
      case INCORRECT:
        return "WRONG";
      case SET:
        return "SET";
      case UNSET:
        return "UNSET";
      default:
        return "?";
    }
  }

  private static Cell newCell(Digit digit) {
    return new Cell(digit);
  }

  private static Cell newCell(Cell other) {
    return new Cell(other);
  }

  private static Cell newCell(Digit solved, Digit digit) {
    return new Cell(solved, digit);
  }

  static class Cell implements Serializable {

    private static final long serialVersionUID = 2L;

    protected transient EnumMap<Digit, CellDigitState> _states =
      new EnumMap<Digit, CellDigitState>(Digit.class);
    protected transient Digit _digit;
    protected transient Digit _solvedDigit;
    protected transient boolean _highlighted;

    public Cell(Digit solvedDigit) {
      _solvedDigit = solvedDigit;
      _digit = null;
      _highlighted = false;
      for (Digit cur: Digit.getAllDigits()) {
        _states.put(cur, CellDigitState.UNSET);
      }
    }

    Cell(Cell other) {
      _states = new EnumMap<Digit, CellDigitState>(other._states);
      _digit = other._digit;
      _highlighted = other._highlighted;
      _solvedDigit = other._solvedDigit;
    }

    public Cell(Digit solvedDigit, Digit digit) {
      _solvedDigit = solvedDigit;
      _digit = digit;
      _highlighted = false;
      for (Digit cur: Digit.getAllDigits()) {
        if (cur == digit) {
          _states.put(cur, CellDigitState.ORIGINAL);
        }
        else {
          _states.put(cur, CellDigitState.INCORRECT);
        }
      }
    }

    public boolean isHighlighted() {
      return _highlighted;
    }

    public boolean highlight() {
      if (_highlighted) {
        return false;
      }
      _highlighted = true;
      return true;
    }

    public boolean removeHighlight() {
      if (!_highlighted) {
        return false;
      }
      _highlighted = false;
      return true;
    }

    public Digit getSolvedDigit() {
      return _solvedDigit;
    }

    public boolean isSet() {
      return _digit != null;
    }

    public Digit getSetDigit() {
      return _digit;
    }

    public CellDigitState getState(Digit digit) {
      return _states.get(digit);
    }

    public boolean setState(Digit digit, CellDigitState state) {
      if (state == CellDigitState.ORIGINAL) {
        throw new IllegalArgumentException("New state not allowed.");
      }
      CellDigitState old = _states.get(digit);
      if (old == CellDigitState.ORIGINAL) {
        throw new RuntimeException("State change not allowed.");
      }
      if (state == old) {
        return false;
      }
      if (state == CellDigitState.SET) {
        _digit = digit;
        for (Digit cur: Digit.getAllDigits()) {
          if (cur == digit) {
            _states.put(cur, CellDigitState.SET);
          }
          else {
            if (_states.get(cur) != CellDigitState.INCORRECT) {
              _states.put(cur, CellDigitState.UNSET);
            }
          }
        }
        if (digit == null) {
          _highlighted = false;
        }
      }
      else if (state == CellDigitState.SOLVED) {
        _digit = digit;
        for (Digit cur: Digit.getAllDigits()) {
          if (cur == digit) {
            _states.put(cur, CellDigitState.SOLVED);
          }
          else {
            _states.put(cur, CellDigitState.INCORRECT);
          }
        }
        if (digit == null) {
          _highlighted = false;
        }
      }
      else if (state == CellDigitState.INCORRECT) {
        if (_digit == digit) {
          _digit = null;
        }
        if (_digit == null) {
          _highlighted = false;
        }
        _states.put(digit, CellDigitState.INCORRECT);
      }
      else if (state == CellDigitState.UNSET) {
        if (_digit == digit) {
          _digit = null;
        }
        if (_digit == null) {
          _highlighted = false;
        }
        state = _states.get(digit);
        if (state == CellDigitState.SOLVED) {
          for (Digit cur: Digit.getAllDigits()) {
            _states.put(cur, CellDigitState.UNSET);
          }
        }
        else {
          _states.put(digit, CellDigitState.UNSET);
        }
      }
      return true;
    }

    public boolean isIncorrect() {
      return _digit != null && /*!_highlighted &&*/ _digit != _solvedDigit;
    }

    private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
      stream.defaultReadObject();
      _states = new EnumMap<Digit, CellDigitState>(Digit.class);
      _highlighted = stream.readBoolean();
      _solvedDigit = Digit.getFromOrd(stream.readByte());
      int b = stream.readByte() & 0xff;
      byte nibble1 = (byte)(b / 16);
      byte nibble2 = (byte)(b % 16);
      if (nibble1 == 15) {
        Digit digit = Digit.getFromOrd(nibble2 - 1);
        _digit = digit;
        for (Digit cur: Digit.getAllDigits()) {
          if (cur == digit) {
            _states.put(cur, CellDigitState.ORIGINAL);
          }
          else {
            _states.put(cur, CellDigitState.INCORRECT);
          }
        }
      }
      else if (nibble1 == 0) {
        Digit digit = Digit.getFromOrd(nibble2 - 1);
        _digit = digit;
        for (Digit cur: Digit.getAllDigits()) {
          if (cur == digit) {
            _states.put(cur, CellDigitState.SOLVED);
          }
          else {
            _states.put(cur, CellDigitState.INCORRECT);
          }
        }
      }
      else {
        if (nibble1 != 0x0e) {
          Digit digit = Digit.getFromOrd(nibble1 - 1);
          _digit = digit;
          for (Digit cur: Digit.getAllDigits()) {
            if (cur == digit) {
              _states.put(cur, CellDigitState.SET);
            }
            else {
              _states.put(cur, CellDigitState.UNSET);
            }
          }
        }
        else {
          for (Digit cur: Digit.getAllDigits()) {
            _states.put(cur, CellDigitState.UNSET);
          }
        }
        for (byte n = 0; n < nibble2; ++n) {
          b = stream.readByte();
          nibble1 = (byte)(b / 16);
          nibble2 = (byte)(b % 16);
          _states.put(Digit.getFromOrd(nibble1 + 1), CellDigitState.INCORRECT);
          if (nibble2 != 0x0f) {
            _states.put(Digit.getFromOrd(nibble2 + 1), CellDigitState.INCORRECT);
          }
        }
      }
    }

    private void writeObject(ObjectOutputStream stream) throws IOException {
      stream.defaultWriteObject();
      stream.writeBoolean(_highlighted);
      stream.writeByte(_solvedDigit.ordinal());
      if (isSet() && getState(_digit) == CellDigitState.ORIGINAL) {
        stream.writeByte(0xf0 + _digit.ordinal() + 1);
      }
      else if (isSet() && getState(_digit) == CellDigitState.SOLVED) {
        stream.writeByte(_digit.ordinal() + 1);
      }
      else {
        byte nibble1;
        if (_digit == null) {
          nibble1 = 0x0e;
        }
        else {
          nibble1 = (byte)(_digit.ordinal() + 1);
        }
        byte nibble2 = 0;
        for (Map.Entry<Digit, CellDigitState> entry: _states.entrySet()) {
          if (entry.getValue() == CellDigitState.INCORRECT) {
            ++nibble2;
          }
        }
        if (nibble2 % 2 == 0) {
          nibble2 /= 2;
        }
        else {
          nibble2 = (byte)(nibble2 / 2 + 1);
        }
        stream.writeByte(nibble1 * 16 + nibble2);
        boolean firstNibble = true;
        int b = 0;
        for (Map.Entry<Digit, CellDigitState> entry: _states.entrySet()) {
          if (entry.getValue() == CellDigitState.INCORRECT) {
            Digit digit = entry.getKey();
            if (firstNibble) {
              b = (digit.ordinal() + 1) * 16;
              firstNibble = false;
            }
            else {
              b += digit.ordinal() + 1;
              stream.writeByte(b);
              firstNibble = true;
            }
          }
        }
        if (!firstNibble) {
          b += 0x0f;
          stream.writeByte(b);
        }
      }
    }

  }

  /*
  static class NewCell extends Cell implements Serializable {

    private static final long serialVersionUID = 1L;

    public NewCell(Digit digit) {
      super(digit);
    }

    public NewCell(Cell other) {
      super(other);
    }

    public NewCell(Digit solved, Digit digit) {
      super(solved, digit);
    }


  }
  */

}

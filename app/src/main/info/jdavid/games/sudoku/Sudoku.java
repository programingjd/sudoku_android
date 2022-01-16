// Copyright 2006 David, Jerome
package info.jdavid.games.sudoku;

import java.util.AbstractSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class Sudoku {

  static boolean SHOW_STEPS = false;

  Cell[][] _cells = new Cell[9][9];
  HLine[] _hlines = new HLine[9];
  VLine[] _vlines = new VLine[9];
  Box[] _boxes = new Box[9];

  private MessageHandler _handler = null;

  private int _cur = -1;
  private int _unresolved = 81;

  private Sudoku(Cell[][] cells, HLine[] hlines, VLine[] vlines, Box[] boxes, int unresolved,
                 MessageHandler handler) {
    this();
    _unresolved = unresolved;
    _handler = handler;
    for (int i=0; i<9; ++i) {
      _hlines[i] = hlines[i].cloneHLine(this);
      _vlines[i] = vlines[i].cloneVLine(this);
      _boxes[i] = boxes[i].cloneBox(this);
      for (int j=0; j<9; ++j) {
        _cells[i][j] = cells[i][j].cloneCell(this);
      }
    }
  }

  public Sudoku() {
  }

  public void setMessageHandler(MessageHandler handler) {
    _handler = handler;
  }

  public MessageHandler getMessageHandler() {
    return  _handler;
  }

  public Digit getDigit(int idx) {
    Cell cell = _cells[idx/9][idx%9];
    if (cell.size() != 1) {
      return null;
    }
    return cell.iterator().next();
  }

  public Sudoku cloneSudoku() {
    return new Sudoku(_cells, _hlines, _vlines, _boxes, _unresolved, _handler);
  }

  boolean init() {
    CellIterator i = iterator();
    boolean modified = false;
    while (i.hasNext()) {
      Cell cell = i.next();
      modified = cell.updateOthers() || modified;
    }
    return modified;
  }

  boolean step() {
    while (init()) {}
    BoxIterator j = new BoxIterator();
    boolean changed = false;
    //int b = 0;
    while (j.hasNext()) {
      if (j.next().updateOthers()) {
        changed = true;
      }
    }
    /*if (!changed) {
      init();
      j = new BoxIterator();
      while (j.hasNext()) {
        if (j.next().updateOthers()) {
          changed = true;
        }
      }
    }*/
    if (!changed) {
      for (int i=0; i<9; ++i) {
        HLine hline = _hlines[i];
        VLine vline = _vlines[i];
        Box box = _boxes[i];
        int idx;
        for (Digit digit: Digit.getAllDigits()) {
          if (!hline.contains(digit)) {
            idx = -1;
            for (Cell cell: hline.getCells()) {
              if (cell.contains(digit)) {
                if (idx != -1) {
                  idx = -1;
                  break;
                }
                else {
                  idx = cell.getIndex();
                }
              }
            }
            if (idx != -1) {
              _cells[idx/9][idx%9].set(digit);
              changed = true;
              break;
            }
          }
          if (!vline.contains(digit)) {
            idx = -1;
            for (Cell cell: vline.getCells()) {
              if (cell.contains(digit)) {
                if (idx != -1) {
                  idx = -1;
                  break;
                }
                else {
                  idx = cell.getIndex();
                }
              }
            }
            if (idx != -1) {
              _cells[idx/9][idx%9].set(digit);
              changed = true;
              break;
            }
          }
          if (!box.contains(digit)) {
            idx = -1;
            for (Cell cell: box.getCells()) {
              if (cell.contains(digit)) {
                if (idx != -1) {
                  idx = -1;
                  break;
                }
                else {
                  idx = cell.getIndex();
                }
              }
            }
            if (idx != -1) {
              _cells[idx/9][idx%9].set(digit);
              changed = true;
              break;
            }
          }
        }
        if (changed) {
          break;
        }
      }
    }
    return changed;
  }

  void print() {
    String str = "   123 456 789\n";
    for (int i=0; i<9; ++i) {
      if (i%3 == 0) {
        str += "\n  #############";
      }
      str += "\n" + (i+1) + ' ';
      for (int j=0; j<9; ++j) {
        if (j%3 == 0) {
          str += "#";
        }
        str += _cells[i][j].toString();
        if (j == 8) {
          str += "#";
        }
      }
      if (i == 8) {
        str += "\n  #############\n";
      }
    }
    log(str);
  }

  private void resolved() {
    if (--_unresolved == 0) {
      /*System.out.println("\nRESOLVED");
      print();
      System.exit(0);*/
      throw new ResolvedException(this);
    }
  }

  public CellIterator iterator() {
    return new CellIterator();
  }

  class CellIterator {

    private int _idx = 0;

    public Cell next() {
      Cell cell = _cells[_idx/9][_idx%9];
      ++_idx;
      return cell;
    }

    public void setNext(Digit n) {
      if (n == null) {
        _cells[_idx/9][_idx%9] = new Cell(_idx);
      }
      else {
        _cells[_idx/9][_idx%9] = new Cell(_idx, n);
      }
      ++_idx;
    }

    int index() {
      return _idx;
    }

    public boolean hasNext() {
      return _idx != 81;
    }

  }

  private class BoxIterator {

    private int _idx = 0;

    public Box next() {
      return _boxes[_idx++];
    }

    public boolean hasNext() {
      return _idx != 9;
    }

  }

  private abstract class Unit extends AbstractSet<Digit> {

    protected int _idx;

    private int _elements = 0;

    private class DigitIterator implements Iterator<Digit> {

      int _unseen;
      int _lastReturned = 0;

      DigitIterator() {
        _unseen = _elements;
      }

      public boolean hasNext() {
        return _unseen != 0;
      }

      public Digit next() {
        if (_unseen == 0)
          throw new NoSuchElementException();
        _lastReturned = _unseen & -_unseen;
        _unseen -= _lastReturned;
        return Digit.getFromOrd(Integer.numberOfTrailingZeros(_lastReturned));
      }

      public void remove() {
        if (_lastReturned == 0)
          throw new IllegalStateException();
        _elements -= _lastReturned;
        _lastReturned = 0;
      }

    }

    int getIndex() {
      return _idx;
    }

    public Iterator<Digit> iterator() {
        return new DigitIterator();
    }

    public int size() {
      return Integer.bitCount(_elements);
    }

    public boolean isEmpty() {
      return _elements == 0;
    }

    public void clear() {
        _elements = 0;
    }

    public boolean contains(Object e) {
      if (e instanceof Digit) {
        return (_elements & (1 << ((Enum)e).ordinal())) != 0;
      }
      return false;
    }

    private boolean superAdd(Digit e) {
      int elements = _elements;
      _elements |= (1 << e.ordinal());
      return _elements != elements;
    }

    public boolean superRemove(Object e) {
      if (e instanceof Digit) {
        int elements = _elements;
        _elements &= ~(1 << ((Enum)e).ordinal());
        return _elements != elements;
      }
      return false;
    }

    protected Unit(int idx, boolean full) {
      super();
      _idx = idx;
      if (full) {
        _elements = -1 >>> -9;
      }
    }

    protected Unit(int idx, Digit fixed) {
      super();
      _idx = idx;
      superAdd(fixed);
    }

    public int hashCode() {
      return 1;
    }

    public boolean equals(Object other) {
      return other instanceof Unit && ((Unit)other)._idx == _idx;
    }

    public boolean add(Digit n) {
      boolean changed = superAdd(n);
      if (changed) {
        updateOthers(n);
        return true;
      }
      return false;
    }

    public boolean remove(Object n) {
      if (n instanceof Digit) {
        return remove((Digit)n, false);
      }
      throw new IllegalArgumentException();
    }

    public boolean remove(Digit n, boolean update) {
      boolean changed = superRemove(n);
      if (changed) {
        if (isEmpty()) {
          if (SHOW_STEPS) {
            print();
          }
          throw new IllegalPathException("_idx = " + _idx + ", _cur = " + _cur);
        }
        if (update) {
          updateOthers(n);
        }
        return true;
      }
      return false;
    }

    protected abstract void updateOthers(Digit n);

    protected void copyValues(Unit u) {
      _elements = u._elements;
    }

  }

  Cell newCell(int idx) {
    return new Cell(idx);
  }

  class Cell extends Unit {

    public Cell(int idx) {
      super(idx, true);
    }

    public Cell(int idx, Digit fixed) {
      super(idx, fixed);
      resolved();
    }

    public Cell cloneCell(Sudoku sudoku) {
      Cell cell = sudoku.newCell(_idx);
      cell.copyValues(this);
      return cell;
    }

    public void set(Digit fixed) {
      Iterator<Digit> i = iterator();
      while (i.hasNext()) {
        Digit value = i.next();
        if (fixed != value) {
          i.remove();
        }
      }
      if (SHOW_STEPS) {
        log("[" + (_idx/9+1) + "][" + (_idx%9+1) + "] = " + fixed + '\n');
        print();
      }
      if (_handler != null) {
        _handler.handleMessage(new FixedNumberMessage(_idx, fixed));
      }
      resolved();
      doUpdateOthers(fixed);
    }

    public boolean remove(Object n) {
      if (n instanceof Digit) {
        boolean changed = remove((Digit)n, false);
        if (changed) {
          if (size() == 1) {
            Digit fixed = iterator().next();
            if (SHOW_STEPS) {
              log("[" + (_idx/9+1) + "][" + (_idx%9+1) + "] = " + fixed + '\n');
              print();
            }
            if (_handler != null) {
              _handler.handleMessage(new FixedNumberMessage(_idx, fixed));
            }
            resolved();
          }
          return true;
        }
      }
      return false;
    }

    public boolean updateOthers() {
      if (size() == 1) {
        return doUpdateOthers(iterator().next());
      }
      return false;
    }

    protected void updateOthers(Digit n) {
      doUpdateOthers(n);
    }

    private boolean doUpdateOthers(Digit n) {
      _cur = _idx;
      int i = _idx/9;
      int j = _idx%9;
      boolean modified = _hlines[i].add(n);
      modified = _vlines[j].add(n) || modified;
      modified = _boxes[i/3*3+j/3].add(n) || modified;
      _cur = -1;
      return modified;
    }

    public String toString() {
      if (size() == 1) {
        return iterator().next().toString();
      }
      else {
        return " ";
      }
    }

  }

  HLine newHLine(int idx) {
    return new HLine(idx);
  }

  class HLine extends Unit {

    public HLine(int idx) {
      super(idx, false);
    }

    public HLine cloneHLine(Sudoku sudoku) {
      HLine hline = sudoku.newHLine(_idx);
      hline.copyValues(this);
      return hline;
    }

    public Cell[] getCells() {
      Cell[] cells = new Cell[9];
      int idx = getIndex();
      System.arraycopy(_cells[idx], 0, cells, 0, 9);
      return cells;
    }

    protected void updateOthers(Digit n) {
      if (size() == 10) {
        if (SHOW_STEPS) {
          print();
        }
        throw new IllegalPathException("_idx = " + _idx + ",   _cur = " + _cur);
      }
      for (int i=0; i<9; ++i) {
        if (_idx*9+i != _cur) {
          _cells[_idx][i].remove(n);
        }
      }
    }

  }

  VLine newVLine(int idx) {
    return new VLine(idx);
  }

  class VLine extends Unit {

    public VLine(int idx) {
      super(idx, false);
    }

    public VLine cloneVLine(Sudoku sudoku) {
      VLine vline = sudoku.newVLine(_idx);
      vline.copyValues(this);
      return vline;
    }

    public Cell[] getCells() {
      Cell[] cells = new Cell[9];
      int idx = getIndex();
      for (int i=0; i<9; ++i) {
        cells[i] = _cells[i][idx];
      }
      return cells;
    }

    protected void updateOthers(Digit n) {
      if (size() == 10) {
        if (SHOW_STEPS) {
          print();
        }
        throw new IllegalPathException("_idx = " + _idx + ", _cur = " + _cur);
      }
      for (int i=0; i<9; ++i) {
        if (i*9+_idx != _cur) {
          _cells[i][_idx].remove(n);
        }
      }
    }

  }

  Box newBox(int idx) {
    return new Box(idx);
  }

  class Box extends Unit {

    public Box(int idx) {
      super(idx, false);
    }

    public Box cloneBox(Sudoku sudoku) {
      Box box = sudoku.newBox(_idx);
      box.copyValues(this);
      return box;
    }

    public Cell[] getCells() {
      Cell[] cells = new Cell[9];
      int idx = getIndex();
      int r = idx / 3 * 3;
      int c = idx % 3 * 3;
      int k = 0;
      for (int i=0; i<3; ++i) {
        for (int j=0; j<3; ++j) {
          cells[k++] = _cells[r+i][c+j];
        }
      }
      return cells;
    }

    protected void updateOthers(Digit n) {
      if (size() == 10) {
        if (SHOW_STEPS) {
          print();
        }
        throw new IllegalPathException("_idx = " + _idx + ", _cur = " + _cur);
      }
      int u = _idx/3;
      int v = _idx%3;
      int mini = u*3;
      int minj = v*3;
      int maxi = mini + 3;
      int maxj = minj + 3;
      for (int i=mini; i<maxi; ++i) {
        for (int j=minj; j<maxj; ++j) {
          if (i*9+j != _cur) {
            _cells[i][j].remove(n);
          }
        }
      }
    }

    public boolean updateOthers() {
      int u = _idx/3;
      int v = _idx%3;
      int mini = u*3;
      int minj = v*3;
      int maxi = mini + 3;
      int maxj = minj + 3;
      boolean changed = false;
      while (iter(mini, maxi, minj, maxj)) {
        changed = true;
      }
      return changed;
    }

    private boolean iter(int mini, int maxi, int minj, int maxj) {
      for (int i=mini; i<maxi; ++i) {
        for (int j=minj; j<maxj; ++j) {
          Cell cell = _cells[i][j];
          if (cell.size() == 1) {
            continue;
          }
          int h1 = mini + (i+1)%3;
          int h2 = mini + (i+2)%3;
          int v1 = minj + (j+1)%3;
          int v2 = minj + (j+2)%3;
          HLine hline1 = _hlines[h1];
          HLine hline2 = _hlines[h2];
          VLine vline1 = _vlines[v1];
          VLine vline2 = _vlines[v2];
          Iterator<Digit> k = cell.iterator();
          while (k.hasNext()) {
            Digit n = k.next();
            HashSet<Integer> possibleIdx = new HashSet<Integer>(9);
            for (int i2=mini; i2<maxi; ++i2) {
              for (int j2=minj; j2<maxj; ++j2) {
                Cell cell2 = _cells[i2][j2];
                if (cell2.contains(n)) {
                  possibleIdx.add(i2*9+j2);
                }
              }
            }
            if (hline1.contains(n)) {
              possibleIdx.remove(h1*9+(j+1)%3);
              possibleIdx.remove(h1*9+(j+2)%3);
            }
            if (hline2.contains(n)) {
              possibleIdx.remove(h2*9+(j+1)%3);
              possibleIdx.remove(h2*9+(j+2)%3);
            }
            if (vline1.contains(n)) {
              possibleIdx.remove(((i+1)%3)*9+v1);
              possibleIdx.remove(((i+2)%3)*9+v1);
            }
            if (vline2.contains(n)) {
              possibleIdx.remove(((i+1)%3)*9+v2);
              possibleIdx.remove(((i+2)%3)*9+v2);
            }
            if (possibleIdx.size() == 1) {
              int idx = possibleIdx.iterator().next();
              Cell cell2 = _cells[idx/9][idx%9];
              if (cell2.contains(n)) {
                cell2.set(n);
                return true;
              }
            }
          }
        }
      }
      return false;
    }

  }

  static class IllegalPathException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public IllegalPathException(String message) {
      super(message);
    }

  }

  static class ResolvedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private Sudoku _sudoku;

    public ResolvedException(Sudoku sudoku) {
      super("Found a solution");
      _sudoku = sudoku.cloneSudoku();
    }

    public Sudoku getSudoku() {
      return _sudoku;
    }

  }

  static void log(String message) {
    System.out.println(message);
  }

  public static final class FixedNumberMessage implements Message {

    private int _fixedIndex;
    private Digit _fixedDigit;

    public FixedNumberMessage(int index, Digit digit) {
      _fixedIndex = index;
      _fixedDigit = digit;
    }

    public int getIndex() {
      return _fixedIndex;
    }

    public String toString() {
      return "[" + (_fixedIndex/9+1) + "][" + (_fixedIndex%9+1) + "] = " + _fixedDigit;
    }

  }

  public static interface Message {

    public int getIndex();

  }

  public static interface MessageHandler {

    public void handleMessage(Message message);

  }

}

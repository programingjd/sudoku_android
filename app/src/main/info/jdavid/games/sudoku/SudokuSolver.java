package info.jdavid.games.sudoku;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.Stack;

public class SudokuSolver implements Sudoku.MessageHandler {

  Stack<Choice> _choices = new Stack<Choice>();

  public SudokuSolver(SudokuLoader loader) {
    _choices.push(new Choice(loader.getSudoku().cloneSudoku()));
  }

  public SudokuSolver(Sudoku sudoku) {
    _choices.push(new Choice(sudoku.cloneSudoku()));
  }

  public SolvedCell suggestNext() {
    Sudoku sudoku = _choices.peek()._sudoku;
    if (sudoku.getMessageHandler() == null) {
      sudoku.setMessageHandler(this);
    }
    try {
      while(sudoku.step()) {}
    }
    catch (IndexedException e) {
      int index = e.getIndex();
      return new SolvedCell(index, sudoku.getDigit(index));
    }
    catch (Sudoku.IllegalPathException e) {
      return null;
    }
    catch (Sudoku.ResolvedException e) {
      return null;
    }
    return null;
  }

  public void handleMessage(Sudoku.Message message) {
    if (message instanceof Sudoku.FixedNumberMessage) {
      throw new IndexedException( message.getIndex());
    }
  }

  public void resolve() {
    Map<Sudoku, Integer> solutions = resolve(-1);
    if (solutions.isEmpty()) {
      Sudoku.log("NO SOLUTION");
    }
    else {
      if (solutions.size() == 1) {
        Sudoku.log("SOLUTION: ");
      }
      else {
        Sudoku.log("SOLUTIONS: ");
      }
      for (Map.Entry<Sudoku, Integer> entry: solutions.entrySet()) {
        Sudoku.log("Difficulty level: " + entry.getValue());
        entry.getKey().print();
      }
    }
  }

  public boolean hasUniqueSolution() {
    Map<Sudoku, Integer> solutions = resolve(2);
    return solutions.size() == 1;
  }

  public SolverResult getUniqueSolutionResult() {
    Sudoku initial = _choices.peek().getSudoku();
    Map<Sudoku, Integer> solutions = resolve(2);
    if (solutions.size() == 1) {
      Map.Entry<Sudoku, Integer> entry = solutions.entrySet().iterator().next();
      return new SolverResult(initial, entry.getKey(), entry.getValue());
    }
    return null;
  }

  public SolverResult getSolution() {
    Sudoku initial = _choices.peek().getSudoku();
    Map<Sudoku, Integer> solutions = resolve(1);
    if (solutions.isEmpty()) {
      return null;
    }
    Map.Entry<Sudoku, Integer> entry = solutions.entrySet().iterator().next();
    return new SolverResult(initial, entry.getKey(), entry.getValue());
  }

  public SolverResult getRandomSolutionResult() {
    Sudoku initial = _choices.peek().getSudoku();
    Map<Sudoku, Integer> solutions = resolve(1);
    if (solutions.isEmpty()) {
      return null;
    }
    Map.Entry<Sudoku, Integer> entry = solutions.entrySet().iterator().next();
    return new SolverResult(initial, entry.getKey(), entry.getValue());
  }

  public Sudoku getRandomSolution() {
    Map<Sudoku, Integer> solutions = resolve(1);
    if (solutions.isEmpty()) {
      return null;
    }
    return solutions.entrySet().iterator().next().getKey();
  }

  public Map<Sudoku, Integer> resolve(int maxSolutions) {
    Map<Sudoku, Integer> solutions = new HashMap<Sudoku, Integer>();
    int difficulty = 1;
    while (!_choices.isEmpty()) {
      Choice choice = _choices.peek();
      if (!choice.next()) {
        _choices.pop();
        continue;
      }
      Sudoku sudoku;
      try {
        sudoku = choice.getSudoku();
        while (sudoku.step()) {
        }
      }
      catch (Sudoku.IllegalPathException e) {
        if (Sudoku.SHOW_STEPS) {
          Sudoku.log("Invalid Path\n");
        }
        while (!choice.next()) {
          if (Sudoku.SHOW_STEPS) {
            Sudoku.log("Branch is impossible\n");
          }
          _choices.pop();
          choice = _choices.peek();
        }
        if (_choices.size() == 1) {
          break;
        }
        continue;
      }
      catch (Sudoku.ResolvedException e) {
        if (Sudoku.SHOW_STEPS) {
          Sudoku.log("SOLUTION:");
          e.getSudoku().print();
        }
        solutions.put(e.getSudoku(), difficulty);
        while (!choice.next()) {
          if (Sudoku.SHOW_STEPS) {
            Sudoku.log("Branch is done\n");
          }
          _choices.pop();
          choice = _choices.peek();
        }
        if (solutions.size() == maxSolutions || _choices.size() == 1) {
          break;
        }
        continue;
      }
      if (Sudoku.SHOW_STEPS) {
        Sudoku.log("Stuck\n");
      }
      Choice c = null;
      Sudoku.CellIterator i = sudoku.iterator();
      while (i.hasNext()) {
        Sudoku.Cell cell = i.next();
        if (cell.size() > 1) {
          c = new Choice(sudoku, cell);
          if (_choices.indexOf(c) != -1) {
            c = null;
            continue;
          }
          if (Sudoku.SHOW_STEPS) {
            int idx = cell._idx;
            Sudoku.log("Branching for [" + (idx/9+1) + "][" + (idx%9+1) + "]\n");
          }
          break;
        }
      }
      if (c != null) {
        _choices.push(c);
        difficulty = Math.max(difficulty, _choices.size());
      }
    }
    return solutions;
  }

  public static class SolverResult {

    private Sudoku _initial;
    private Sudoku _solved;
    private int _difficulty;

    public SolverResult(Sudoku initialSudoku, Sudoku solvedSudoku, int difficulty) {
      _initial = initialSudoku;
      _solved = solvedSudoku;
      _difficulty = difficulty;
    }

    public Sudoku getInitialSudoku() {
      return _initial;
    }

    public Sudoku getSolvedSudoku() {
      return _solved;
    }

    public int getDifficulty() {
      return _difficulty;
    }

  }

  static class Choice {

    private Sudoku _sudoku;
    private Sudoku.Cell _cell = null;
    private Stack<Digit> _possibles = new Stack<Digit>();

    private static final Random RANDOM = new Random();

    public Choice(Sudoku sudoku) {
      _sudoku = sudoku;
    }

    public Choice(Sudoku sudoku, Sudoku.Cell cell) {
      _sudoku = sudoku;
      _cell = cell;
      Iterator<Digit> i = cell.iterator();
      while (i.hasNext()) {
        _possibles.push(i.next());
      }
    }

    public Sudoku getSudoku() {
      Sudoku sudoku = _sudoku.cloneSudoku();
      if (_cell != null) {
        int idx = _cell._idx;
        if (Sudoku.SHOW_STEPS) {
          Sudoku.log("Branch value for [" + (idx/9+1) + "][" + (idx%9+1) + "] = " +
                     _possibles.peek() + " out of " + _possibles + '\n');
        }
        int index = RANDOM.nextInt(_possibles.size());
        Digit digit = _possibles.remove(index);
        // Digit digit = _possibles.pop();
        sudoku._cells[idx/9][idx%9].set(digit);
      }
      return sudoku;
    }

    public boolean next() {
      return (!_possibles.empty() || _cell == null);
    }

  }

  static class IndexedException extends RuntimeException {

    private int _index;

    public IndexedException(int index) {
      super();
      _index = index;
    }

    public int getIndex() {
      return _index;
    }

  }

  public class SolvedCell {

    private int _index;
    private Digit _value;

    public SolvedCell(int index, Digit value) {
      _index = index;
      _value = value;
    }

    public int getIndex() {
      return _index;
    }

    public Digit getValue() {
      return _value;
    }

  }

}

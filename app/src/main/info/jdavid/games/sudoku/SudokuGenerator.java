package info.jdavid.games.sudoku;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.Vector;

public class SudokuGenerator {

  private static final Random RANDOM = new Random();

  /*
  static {
    long seed = 5819479618949L; //System.nanoTime();
    System.out.println("Seed: " + seed);
    seed += 8682522807148012L;
    RANDOM.setSeed(seed);
  }
  */

  private static final Vector<Integer> INDICES = new Vector<Integer>(81);
  private static final Vector<Digit> DIGITS = new Vector<Digit>(9);

  static {
    for (int i=0; i<81; ++i) {
      INDICES.add(i);
    }
    for (Digit digit: Digit.getAllDigits()) {
      DIGITS.add(digit);
    }
  }

  private static final int[] ROTATION1 = new int[] {
    72, 63, 54, 45, 36, 27, 18, 9,  0,
    73, 64, 55, 46, 37, 28, 19, 10, 1,
    74, 65, 56, 47, 38, 29, 20, 11, 2,
    75, 66, 57, 48, 39, 30, 21, 12, 3,
    76, 67, 58, 49, 40, 31, 22, 13, 4,
    77, 68, 59, 50, 41, 32, 23, 14, 5,
    78, 69, 60, 51, 42, 33, 24, 15, 6,
    79, 70, 61, 52, 43, 34, 25, 16, 7,
    80, 71, 62, 53, 44, 35, 26, 17, 8,
  };

  private static final int[] ROTATION2 = new int[] {
    8, 17, 26, 35, 44, 53, 62, 71, 80,
    7, 16, 25, 34, 43, 52, 61, 70, 79,
    6, 15, 24, 33, 42, 51, 60, 69, 78,
    5, 14, 23, 32, 41, 50, 59, 68, 77,
    4, 13, 22, 31, 40, 49, 58, 67, 76,
    3, 12, 21, 30, 39, 48, 57, 66, 75,
    2, 11, 20, 29, 38, 47, 56, 65, 74,
    1, 10, 19, 28, 37, 46, 55, 64, 73,
    0,  9, 18, 27, 36, 45, 54, 63, 72,
  };

  public static Sudoku shuffle(Sudoku sudoku) {
    Collections.shuffle(DIGITS, RANDOM);
    Digit[] scramble = DIGITS.toArray(new Digit[9]);
    Digit[] digitsInitial = new Digit[81];
    if (RANDOM.nextBoolean()) {
      // rotate 180
      Digit digit;
      for (int i=0; i<81; ++i) {
        int idx = 80 - i;
        digit = sudoku.getDigit(idx);
        if (digit == null) {
          digitsInitial[i] = null;
        }
        else {
          digitsInitial[i] = scramble[digit.ordinal()];
        }
      }
    }
    else if (RANDOM.nextBoolean()) {
      // rotate 90
      if (RANDOM.nextBoolean()) {
        // clockwise
        Digit digit;
        for (int i=0; i<81; ++i) {
          int idx = ROTATION1[i];
          digit = sudoku.getDigit(idx);
          if (digit == null) {
            digitsInitial[i] = null;
          }
          else {
            digitsInitial[i] = scramble[digit.ordinal()];
          }
        }
      }
      else {
        // anti-clockwise
        Digit digit;
        for (int i=0; i<81; ++i) {
          int idx = ROTATION2[i];
          digit = sudoku.getDigit(idx);
          if (digit == null) {
            digitsInitial[i] = null;
          }
          else {
            digitsInitial[i] = scramble[digit.ordinal()];
          }
        }
      }
    }
    else {
      Digit digit;
      for (int i=0; i<81; ++i) {
        digit = sudoku.getDigit(i);
        if (digit == null) {
          digitsInitial[i] = null;
        }
        else {
          digitsInitial[i] = scramble[digit.ordinal()];
        }
      }
    }
    Sudoku shuffled = new Sudoku();
    for (int l=0; l<9; ++l) {
      shuffled._hlines[l] = shuffled.newHLine(l);
      shuffled._vlines[l] = shuffled.newVLine(l);
      shuffled._boxes[l] = shuffled.newBox(l);
    }
    Sudoku.CellIterator i = shuffled.iterator();
    int idx = 0;
    while (i.hasNext()) {
      i.setNext(digitsInitial[idx]);
      ++idx;
    }
    return shuffled;
  }

  public SudokuSolver.SolverResult generate(DifficultyLevel difficultyLevel) {
//  ==========================================================
//  Difficulty Level:  Casual
//  ----------------------------------------------------------
//  {1=10000}
//  ----------------------------------------------------------
//   (90.912)
//  ==========================================================
//  Difficulty Level:  Normal
//  ----------------------------------------------------------
//  {1=10000}
//  ----------------------------------------------------------
//   (300.098)
//  ==========================================================
//  Difficulty Level:  Intermediate
//  ----------------------------------------------------------
//  {1=7090, 2=2910}
//  ----------------------------------------------------------
//   (192.709)
//  ==========================================================
//  Difficulty Level:  Advanced
//  ----------------------------------------------------------
//  {1=706, 2=5020, 3=4274}
//  ----------------------------------------------------------
//   (543.064)
//  ==========================================================
//  Difficulty Level:  Expert
//  ----------------------------------------------------------
//  {1=464, 2=3894, 3=2832, 4=1731, 5=1079}
//  ----------------------------------------------------------
//   (532.859)
//  ==========================================================
//  Difficulty Level:  Challenge
//  ----------------------------------------------------------
//  {1=447, 2=3766, 3=2657, 4=1506, 5=874, 6=432, 7=195, 8=84, 9=24, 10=12, 11=2, 12=1}
//  ----------------------------------------------------------
//   (532.929)
//  ==========================================================
    if (difficultyLevel == null) {
      difficultyLevel = DifficultyLevel.CHALLENGE;
    }
    SudokuSolver solver = new SudokuSolver(new SeedLoader(RANDOM));
    Sudoku solution = solver.getRandomSolution();
    Sudoku sudoku = solution.cloneSudoku();
    SudokuSolver.SolverResult result = new SudokuSolver.SolverResult(sudoku, sudoku, 0);
    int min = difficultyLevel.getMinimumLevel();
    int minCount = getMinCount(difficultyLevel) + RANDOM.nextInt(5);
    int max = difficultyLevel.getMaximumLevel();
    int maxCount = getMaxCount(difficultyLevel) - RANDOM.nextInt(5);
    int loops = 4;
    int n = 81;
    Map<SudokuSolver.SolverResult, Integer> results =
      new LinkedHashMap<SudokuSolver.SolverResult, Integer>();
    try {
      while (result.getDifficulty() < min && loops-- > 0) {
        int m = 10;
        for (int idx: INDICES.toArray(new Integer[81])) {
          Sudoku.Cell cell = sudoku._cells[idx/9][idx%9];
          if (cell.size() > 1) {
            try {
              ++n;
              cell.set(solution.getDigit(idx));
            }
            catch (Sudoku.ResolvedException ignored) {}
            if (--m == 0) {
              break;
            }
          }
        }
        Collections.shuffle(INDICES, RANDOM);
        for (int idx: INDICES.toArray(new Integer[81])) {
          if (sudoku.getDigit(idx) == null) {
            continue;
          }
          Sudoku test = new Sudoku();
          for (int l=0; l<9; ++l) {
            test._hlines[l] = test.newHLine(l);
            test._vlines[l] = test.newVLine(l);
            test._boxes[l] = test.newBox(l);
          }
          Sudoku.CellIterator i1 = sudoku.iterator();
          Sudoku.CellIterator i2 = test.iterator();
          while (i1.hasNext()) {
            Sudoku.Cell cell = i1.next();
            if (cell.size() == 1) {
              if (idx != cell._idx) {
                i2.setNext(cell.iterator().next());
                continue;
              }
            }
            i2.setNext(null);
          }
          solver = new SudokuSolver(test);
          SudokuSolver.SolverResult solved = solver.getUniqueSolutionResult();
          if (solved == null) {
            continue;
          }
          if (solver.hasUniqueSolution()) {
            if (n < minCount) {
              break;
            }
            int difficulty = solved.getDifficulty();
            if (n > maxCount) {
              if (difficulty <= max) {
                --n;
                sudoku = test;
                result = solved;
              }
            }
            else {
              if (difficulty <= max) {
                --n;
                sudoku = test;
                result = solved;
                if (n < (maxCount + minCount) / 2) {
                  break;
                }
              }
            }
          }
        }
        results.put(result, n);
      }
      //return result;
      result = null;
      int maxDifficulty = 0;
      int maxUnresolved = 0;
      for (Map.Entry<SudokuSolver.SolverResult, Integer> entry: results.entrySet()) {
        SudokuSolver.SolverResult cur = entry.getKey();
        int unresolved = entry.getValue();
        int difficulty = cur.getDifficulty();
        if (difficulty > maxDifficulty) {
          maxDifficulty = difficulty;
          maxUnresolved = unresolved;
          result = cur;
        }
        else if (difficulty == maxDifficulty) {
          if (unresolved > maxUnresolved) {
            maxUnresolved = unresolved;
            result = cur;
          }
        }
      }
      return result;
    }
    finally {
      /*
      System.out.println("Min count: " + minCount);
      System.out.println("Max count: " + maxCount);
      System.out.println("Loops: " + loops);
      */
    }
  }

  private static int getMinCount(DifficultyLevel level) {
    switch (level) {
      case CASUAL: {
        return 30;
      }
      case NORMAL: {
        return 15;
      }
      case INTERMEDIATE: {
        return 20;
      }
      case ADVANCED: {
        return 15;
      }
      case EXPERT: {
        return 10;
      }
      case CHALLENGE: {
        return 10;
      }
      default: {
        throw new IllegalArgumentException("Unexpected difficulty level.");
      }
    }
  }

  private static int getMaxCount(DifficultyLevel level) {
    switch (level) {
      case CASUAL: {
        return 41;
      }
      case NORMAL: {
        return 30;
      }
      case INTERMEDIATE: {
        return 35;
      }
      case ADVANCED: {
        return 30;
      }
      case EXPERT: {
        return 25;
      }
      case CHALLENGE: {
        return 20;
      }
      default: {
        throw new IllegalArgumentException("Unexpected difficulty level.");
      }
    }
  }

  public SudokuSolver.SolverResult generate2(DifficultyLevel difficultyLevel) {
//  ==========================================================
//  Difficulty Level:  Casual
//  ----------------------------------------------------------
//  {1=10000}
//  ----------------------------------------------------------
//   (81.033)
//  ==========================================================
//  Difficulty Level:  Normal
//  ----------------------------------------------------------
//  {1=10000}
//  ----------------------------------------------------------
//   (308.979)
//  ==========================================================
//  Difficulty Level:  Intermediate
//  ----------------------------------------------------------
//  {1=8639, 2=1361}
//  ----------------------------------------------------------
//   (155.288)
//  ==========================================================
//  Difficulty Level:  Advanced
//  ----------------------------------------------------------
//  {1=5994, 2=2420, 3=1586}
//  ----------------------------------------------------------
//   (242.418)
//  ==========================================================
//  Difficulty Level:  Expert
//  ----------------------------------------------------------
//  {1=4267, 2=2323, 3=1706, 4=1074, 5=630}
//  ----------------------------------------------------------
//   (360.874)
//  ==========================================================
//  Difficulty Level:  Challenge
//  ----------------------------------------------------------
//  {1=4269, 2=2192, 3=1595, 4=987, 5=524, 6=254, 7=111, 8=52, 9=12, 10=3, 11=1}
//  ----------------------------------------------------------
//   (362.546)
//  ==========================================================

    if (difficultyLevel == null) {
      difficultyLevel = DifficultyLevel.CHALLENGE;
    }
    SudokuSolver solver = new SudokuSolver(new SeedLoader(RANDOM));
    Sudoku sudoku = solver.getRandomSolution();
    SudokuSolver.SolverResult result = null;
    Collections.shuffle(INDICES, RANDOM);
    int min = difficultyLevel.getMinimumLevel();
    int max = difficultyLevel.getMaximumLevel();
    boolean reduceCount = difficultyLevel.reduceCount();
    int maxCount = -1;
    int n = -1;
    for (int idx: INDICES.toArray(new Integer[81])) {
      Sudoku test = new Sudoku();
      for (int l=0; l<9; ++l) {
        test._hlines[l] = test.newHLine(l);
        test._vlines[l] = test.newVLine(l);
        test._boxes[l] = test.newBox(l);
      }
      Sudoku.CellIterator i1 = sudoku.iterator();
      Sudoku.CellIterator i2 = test.iterator();
      while (i1.hasNext()) {
        Sudoku.Cell cell = i1.next();
        if (cell.size() == 1) {
          if (idx != cell._idx) {
            i2.setNext(cell.iterator().next());
            continue;
          }
        }
        i2.setNext(null);
      }
      solver = new SudokuSolver(test);
      SudokuSolver.SolverResult solved = solver.getUniqueSolutionResult();
      if (solved == null) {
        continue;
      }
      if (difficultyLevel != null) {
        Integer difficulty = solved.getDifficulty();
        if (difficulty > max) {
          continue;
        }
      }
      if (solver.hasUniqueSolution()) {
        sudoku = test;
        result = solved;
      }
      if (!reduceCount) {
        if (maxCount == -1) {
          int log = (int)Math.round(Math.log(max) * 10 * 2);
          maxCount = 35 + RANDOM.nextInt(10 + log);
        }
        if (++n > maxCount) {
          Integer difficulty = solved.getDifficulty();
          if (difficulty > max) {
            continue;
          }
          else if (difficulty < min && n < (maxCount + 10)) {
            continue;
          }
          break;
        }
      }
    }
    return result;
  }

  private static class SeedLoader implements SudokuLoader {

    private Sudoku _seed;

    public SeedLoader(Random random) {
      Sudoku sudoku = new Sudoku();
      for (int l=0; l<9; ++l) {
        sudoku._hlines[l] = sudoku.newHLine(l);
        sudoku._vlines[l] = sudoku.newVLine(l);
        sudoku._boxes[l] = sudoku.newBox(l);
      }
      Sudoku.CellIterator i = sudoku.iterator();
      int idx = -1;
      int n = -1;
      Collections.shuffle(DIGITS, RANDOM);
      Digit[] scramble = DIGITS.toArray(new Digit[9]);
      while (i.hasNext()) {
        ++idx;
        /*
        if (idx == 0 || idx == 13 || idx == 26 ||
            idx == 30 || idx == 43 || idx == 47 ||
            idx == 55 || idx == 68 || idx == 78) {
          int ord = random.nextInt(9);
          i.setNext(Digit.getFromOrd(ord));
        }
        */
        if (idx < 27 && idx%9 < 3) {
          //i.setNext(Digit.getFromOrd(++n));
          i.setNext(scramble[++n]);
        }
        else if (idx == 30 || idx == 43 || idx == 67 || idx == 80) {
          int ord = random.nextInt(9);
          i.setNext(Digit.getFromOrd(ord));
        }
        else {
          i.setNext(null);
        }
      }
      _seed = sudoku;
    }

    public Sudoku getSudoku() {
      return _seed;
    }

  }

}

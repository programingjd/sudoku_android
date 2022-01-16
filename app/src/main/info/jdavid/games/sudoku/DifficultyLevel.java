package info.jdavid.games.sudoku;

public enum DifficultyLevel {

  CASUAL(1, 1, false),
  NORMAL(1, 1, true),
  INTERMEDIATE(1, 2, false),
  ADVANCED(2, 3, false),
  EXPERT(2, 5, true),
  CHALLENGE(4, 50, true);

  private int _min = 1;
  private int _max = 1;
  private boolean _reduceCount = false;

  private DifficultyLevel(int min, int max, boolean reduceCount) {
    _min = min;
    _max = max;
    _reduceCount = reduceCount;
  }

  public int getMinimumLevel() {
    return _min;
  }

  public int getMaximumLevel() {
    return _max;
  }

  public boolean reduceCount() {
    return _reduceCount;
  }

}

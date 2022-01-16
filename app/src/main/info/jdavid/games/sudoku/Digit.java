package info.jdavid.games.sudoku;

public enum Digit {

  ONE, TWO, THREE, FOUR, FIVE, SIX, SEVEN, EIGHT, NINE;

  public String toString() {
    return String.valueOf(ordinal() + 1);
  }

  public static Digit getFromOrd(int ord) {
    switch(ord) {
      case 0:
        return ONE;
      case 1:
        return TWO;
      case 2:
        return THREE;
      case 3:
        return FOUR;
      case 4:
        return FIVE;
      case 5:
        return SIX;
      case 6:
        return SEVEN;
      case 7:
        return EIGHT;
      case 8:
        return NINE;
      default:
        return null;
    }
  }

  public static Digit[] getAllDigits() {
    return _all;
  }

  private static final Digit[] _all =
    new Digit[] { ONE, TWO, THREE, FOUR, FIVE, SIX, SEVEN, EIGHT, NINE };

}

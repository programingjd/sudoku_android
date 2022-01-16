package info.jdavid.games.sudoku;

public class SudokuModelString {

  public static String getGrid(SudokuModel model) {
    int idx = 0;
    char sep = '#';
    StringBuilder builder = new StringBuilder(38*19);
    for (int i=0; i<37; ++i) {
      builder.append(sep);
    }
    for (int r=0; r<9; ++r) {
      builder.append('\n');
      builder.append(sep);
      for (int c=0; c<9; ++c) {
        Digit digit =  model.getCellSetDigit(idx);
        if (digit == null) {
          builder.append("   ");
        }
        else {
          CellDigitState state = model.getCellDigitState(idx, digit);
          if (state == CellDigitState.ORIGINAL) {
            builder.append('[');
            builder.append(digit.toString());
            builder.append(']');
          }
          else if (model.isCellHighlighted(idx)) {
            builder.append('(');
            builder.append(digit.toString());
            builder.append(')');
          }
          else {
            builder.append(' ');
            builder.append(digit.toString());
            builder.append(' ');
          }
        }
        builder.append(sep);
        ++idx;
      }
      builder.append('\n');
      for (int i=0; i<37; ++i) {
        builder.append(sep);
      }      
    }
    builder.append('\n');
    return builder.toString();
  }  

  public static String getString(SudokuModel model) {
    StringBuilder builder = new StringBuilder(81);
    for (int i=0; i<81; ++i) {
      Digit digit = model.getCellSetDigit(i);
      char d = '0';
      if (digit != null) {
        switch (digit) {
          case ONE:
            d = '1';
            break;
          case TWO:
            d = '2';
            break;
          case THREE:
            d = '3';
            break;
          case FOUR:
            d = '4';
            break;
          case FIVE:
            d = '5';
            break;
          case SIX:
            d = '6';
            break;
          case SEVEN:
            d = '7';
            break;
          case EIGHT:
            d = '8';
            break;
          case NINE:
            d = '9';
            break;
        }
      }
      builder.append(d);
    }
    return builder.toString();
  }

  public static String getUndos(SudokuModel model) {
    String str = "";
    if (model instanceof SudokuModelImpl) {
      str += "Undos: \n";
      for (SudokuAction action: ((SudokuModelImpl)model)._undoActions) {
        str += action.getDescription() + '\n';
      }
    }
    return str;
  }

  public static String getRedos(SudokuModel model) {
    String str = "";
    if (model instanceof SudokuModelImpl) {
      str += "Redos: \n";
      for (SudokuAction action: ((SudokuModelImpl)model)._redoActions) {
        str += action.getDescription() + '\n';
      }
    }
    return str;
  }

  public static String getDifficultyLevel(SudokuModel model) {
    return "Difficulty Level: " + model.getDifficultyLevel().name();
  }

}

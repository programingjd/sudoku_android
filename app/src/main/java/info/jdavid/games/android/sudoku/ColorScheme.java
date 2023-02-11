package info.jdavid.games.android.sudoku;

import android.content.Context;
import android.graphics.drawable.Drawable;

public enum ColorScheme {

  BRIGHT(R.string.bright,
         new int[] {
          R.color.grid_selection_bright, R.color.grid_highlight_bright, R.color.grid_border_bright,
          R.color.grid_foreground_bright, R.color.grid_background_bright },
        new int[] { R.drawable.arrow_right_black, R.drawable.arrow_left_black,
                    R.drawable.lightbulb_black, R.drawable.menu_black }),
  DARK(R.string.dark,
       new int[] {
        R.color.grid_selection_dark, R.color.grid_highlight_dark, R.color.grid_border_dark,
        R.color.grid_foreground_dark, R.color.grid_background_dark} ,
      new int[] { R.drawable.arrow_right_white, R.drawable.arrow_left_white,
                  R.drawable.lightbulb_white, R.drawable.menu_white }),
  FANCY(R.string.fancy,
        new int[] {
          R.color.grid_selection_fancy, R.color.grid_highlight_fancy, R.color.grid_border_fancy,
          R.color.grid_foreground_fancy, R.color.grid_background_fancy },
        new int[] { R.drawable.arrow_right_black, R.drawable.arrow_left_black,
                    R.drawable.lightbulb_black, R.drawable.menu_black });

  private int[] _colorIds;
  private int[] _imageIds;
  private int _name;

  private ColorScheme(int name, int[] colorIds, int[] imageIds) {
    _colorIds = colorIds;
    _imageIds = imageIds;
    _name = name;
  }

  public String toString(Context context) {
    return context.getResources().getString(_name);
  }

  public int getColor(Context context, ColorCategory category) {
    return context.getResources().getColor(_colorIds[category.ordinal()]);
  }

  public Drawable getDrawable(Context context, ImageCategory category) {
    return context.getResources().getDrawable(_imageIds[category.ordinal()]);
  }

  private static ColorScheme _current = BRIGHT;

  public static final String NAME_KEY = "Name";
  public static final String VALUE_KEY = "ColorScheme";

  public static ColorScheme getCurrentColorScheme() {
    return _current;
  }

  public static boolean setColorScheme(ColorScheme scheme) {
    if (_current != scheme) {
      _current = scheme;
      return true;
    }
    return false;
  }

  public static ColorScheme[] getAllColorSchemes() {
    return _all;
  }

  private static final ColorScheme[] _all =
    new ColorScheme[] { BRIGHT, DARK, FANCY };

  public static enum ColorCategory {
    GRID_SELECTION, GRID_HIGHLIGHT, GRID_BORDER, GRID_FOREGROUND, GRID_BACKGROUND
  }

  public static enum ImageCategory {
    ARROW_RIGHT, ARROW_LEFT, LIGHTBULB, MENU
  }

}

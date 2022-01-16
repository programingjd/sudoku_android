package info.jdavid.games.android;

import android.app.Dialog;
import android.content.Context;
import android.view.Window;
import info.jdavid.games.android.sudoku.R;

public class HelpDialog extends Dialog {

  public HelpDialog(Context context) {
    super(context, R.style.HelpDialog);
    setCanceledOnTouchOutside(false);
    setCancelable(true);
    requestWindowFeature(Window.FEATURE_NO_TITLE);
  }

  @Override
  public boolean onSearchRequested() {
    return false;
  }

}

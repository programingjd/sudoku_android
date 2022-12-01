package info.jdavid.games.android;

import android.app.ProgressDialog;
import android.content.Context;

public class ProgressMessageDialog extends ProgressDialog {

  public ProgressMessageDialog(Context context) {
    super(context);
    setCanceledOnTouchOutside(false);
    setCancelable(false);
  }

  @Override
  public boolean onSearchRequested() {
    return false;
  }

}

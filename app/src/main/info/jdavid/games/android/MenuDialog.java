package info.jdavid.games.android;

import android.app.Dialog;
import android.content.Context;

public class MenuDialog extends Dialog {

  public MenuDialog(Context context, boolean cancelable) {
    super(context/*, R.style.MenuDialog*/);
    setCanceledOnTouchOutside(false);
    setCancelable(cancelable);
  }

  @Override
  public boolean onSearchRequested() {
    return false;
  }  

}

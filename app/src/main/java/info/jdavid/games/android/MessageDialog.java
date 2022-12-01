package info.jdavid.games.android;

import android.app.Dialog;
import android.content.Context;
import android.view.Window;
import android.widget.TextView;
import info.jdavid.games.android.sudoku.R;

public class MessageDialog extends Dialog {

  public MessageDialog(Context context) {
    super(context, R.style.MessageDialog);
    setCanceledOnTouchOutside(true);
    setCancelable(true);
    requestWindowFeature(Window.FEATURE_NO_TITLE);
    setContentView(R.layout.message);
  }

  public void setMessage(String message) {
    ((TextView)findViewById(R.id.message)).setText(message);
  }

  @Override
  public boolean onSearchRequested() {
    return false;
  }

}

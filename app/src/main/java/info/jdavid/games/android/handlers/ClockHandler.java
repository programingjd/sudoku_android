package info.jdavid.games.android.handlers;

import android.os.Handler;
import android.os.Message;
import android.widget.TextView;

import java.lang.ref.WeakReference;

import info.jdavid.games.android.sudoku.SudokuApplication;

public class ClockHandler extends Handler {

  private final WeakReference<TextView> _viewRef;

  public ClockHandler(TextView view) {
    super(view.getContext().getMainLooper());
    _viewRef = new WeakReference<TextView>(view);
  }

  @Override
  public void handleMessage(Message message) {
    TextView view = _viewRef.get();
    if (view != null) {
      view.setText(clockLabel(message.what));
      ((SudokuApplication)view.getContext().getApplicationContext()).setClock(message.what);
      sendEmptyMessageDelayed(message.what+1, 1000);
    }
  }

  private String clockLabel(int clock) {
    if (clock == 0) return "";
    int secs = clock % 60;
    int mins = (clock / 60) % 60;
    int hours = (clock / 3600);
    String ss = secs > 9 ? String.valueOf(secs) : "0" + secs;
    String mm = mins > 9 ? String.valueOf(mins) : "0" + mins;
    String hh = hours > 0 ? String.valueOf(hours) : "";
    return hh.length() == 0 ? mm + ":" + ss : hh + ":" + mm + ":" + ss;
  }

}

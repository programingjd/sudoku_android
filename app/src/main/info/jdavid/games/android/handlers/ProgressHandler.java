package info.jdavid.games.android.handlers;

import java.lang.ref.WeakReference;

import android.app.Activity;
import android.os.Handler;
import android.os.Message;
import info.jdavid.games.android.ProgressListener;

public class ProgressHandler extends Handler implements ProgressListener {

  private final WeakReference<Activity> _activityRef;

  public ProgressHandler(Activity activity) {
    super(activity.getMainLooper());
    _activityRef = new WeakReference<Activity>(activity);
  }

  @Override
  public void handleMessage(Message message) {
    if (message.what >= 0) {
      Activity activity = _activityRef.get();
      if (activity != null) {
        activity.showDialog(message.what);
      }
    }
    else {
      Activity activity = _activityRef.get();
      if (activity != null) {
        activity.removeDialog(-message.what);
      }
    }
  }

  public void progressStarted(int dialogID) {
    sendEmptyMessage(dialogID);
  }

  public void progressEnded(int dialogID) {
    sendEmptyMessage(-dialogID);
  }

}

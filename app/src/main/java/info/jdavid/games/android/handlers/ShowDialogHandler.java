package info.jdavid.games.android.handlers;

import java.lang.ref.WeakReference;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.view.View;

public class ShowDialogHandler extends Handler {

  private WeakReference<Activity> _activityRef;

  public ShowDialogHandler(Activity activity) {
    super(activity.getMainLooper());
    _activityRef = new WeakReference<Activity>(activity);
  }

  @Override
  public void handleMessage(Message message) {
    Activity activity = _activityRef.get();
    if (activity != null) {
      activity.showDialog(message.what);
    }
  }

}

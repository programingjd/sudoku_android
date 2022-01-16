package info.jdavid.games.android.handlers;

import java.lang.ref.WeakReference;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.view.View;
import info.jdavid.games.android.Refreshable;

public class RefreshHandler extends Handler {

  private WeakReference<Activity> _activityRef;

  public RefreshHandler(Activity activity) {
    super(activity.getMainLooper());
    _activityRef = new WeakReference<Activity>(activity);
  }

  @Override
  public void handleMessage(Message message) {
    Activity activity = _activityRef.get();
    if (activity instanceof Refreshable) {
      ((Refreshable)activity).refreshContent();
    }
  }

}

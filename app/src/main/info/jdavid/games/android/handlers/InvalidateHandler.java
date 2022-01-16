package info.jdavid.games.android.handlers;

import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.LinkedHashSet;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.view.View;

public class InvalidateHandler extends Handler {

  private final Collection<WeakReference<View>> _viewRefs;

  public InvalidateHandler(View view) {
    super(view.getContext().getMainLooper());
    _viewRefs = new LinkedHashSet<WeakReference<View>>();
    _viewRefs.add(new WeakReference<View>(view));
  }

  public InvalidateHandler(Context context, View... views) {
    super(context.getMainLooper());
    _viewRefs = new LinkedHashSet<WeakReference<View>>(views.length);
    for (View view: views) {
      _viewRefs.add(new WeakReference<View>(view));      
    }
  }

  @Override
  public void handleMessage(Message message) {
    for (WeakReference<View> viewRef: _viewRefs) {
      View view = viewRef.get();
      if (view != null) {
        view.invalidate();
      }
    }
  }

}

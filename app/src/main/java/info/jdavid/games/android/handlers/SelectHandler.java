package info.jdavid.games.android.handlers;

import java.lang.ref.WeakReference;

import android.os.Handler;
import android.os.Message;
import android.view.View;
import info.jdavid.games.android.sudoku.views.GridOverlayView;

public class SelectHandler extends Handler {

  private final WeakReference<GridOverlayView> _viewRef;

  public SelectHandler(GridOverlayView view) {
    super(view.getContext().getMainLooper());
    _viewRef = new WeakReference<GridOverlayView>(view);
  }

  @Override
  public void handleMessage(Message message) {
    GridOverlayView view = _viewRef.get();
    if (view != null) {
      view.setSelectedIndex(message.what);
    }
  }

}

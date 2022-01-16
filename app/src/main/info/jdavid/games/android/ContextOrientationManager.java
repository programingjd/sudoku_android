package info.jdavid.games.android;

import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.opengl.Matrix;

public class ContextOrientationManager implements SensorEventListener {

  private WeakReference<Context> _context;
  private Collection<WeakReference<OrientationChangeListener>> _listeners = null;

  private Orientation _orientation = Orientation.UNDEFINED;
  private float[] _gravity = null;
  private float[] _magnetic = null;
  private float[] _rotation = new float[16];
  private float[] _inclination = new float[16];

  public ContextOrientationManager(Context context) {
    _context = new WeakReference<Context>(context);
  }

  public void addOrientationChangeListener(OrientationChangeListener l) {
    if (l != null) {
      if (getListeners().isEmpty()) {
        startListening();
      }
      _listeners.add(new WeakReference<OrientationChangeListener>(l));
      if (_orientation != Orientation.UNDEFINED) {
        l.onOrientationChanged(_orientation);
      }
    }
  }

  public void removeOrientationChangeListener(OrientationChangeListener l) {
    if (l != null) {
      Iterator<WeakReference<OrientationChangeListener>> i = _listeners.iterator();
      while (i.hasNext()) {
        WeakReference<OrientationChangeListener> ref = i.next();
        OrientationChangeListener listener = ref.get();
        if (listener == null) {
          i.remove();
        }
        else if (listener == l) {
          i.remove();
        }
      }
    }
    if (_listeners.isEmpty()) {
      stopListening();
    }
  }

  private Collection<OrientationChangeListener> getListeners() {
    if (_listeners == null) {
      _listeners = new LinkedHashSet<WeakReference<OrientationChangeListener>>(2);
    }
    Collection<OrientationChangeListener> listeners =
      new LinkedHashSet<OrientationChangeListener>(_listeners.size());
    Iterator<WeakReference<OrientationChangeListener>> i = _listeners.iterator();
    while (i.hasNext()) {
      WeakReference<OrientationChangeListener> ref = i.next();
      OrientationChangeListener listener = ref.get();
      if (listener == null) {
        i.remove();
      }
      else {
        listeners.add(listener);
      }
    }
    return listeners;
  }

  private void startListening() {
    Context context = _context.get();
    if (context != null) {
      SensorManager sensorManager = (SensorManager)context.getSystemService(Context.SENSOR_SERVICE);
      if (sensorManager != null) {
        List<Sensor> accelerometers = sensorManager.getSensorList(Sensor.TYPE_ACCELEROMETER);
        List<Sensor> magneticSensors = sensorManager.getSensorList(Sensor.TYPE_MAGNETIC_FIELD);
        if (accelerometers != null && magneticSensors != null &&
            !accelerometers.isEmpty() && !magneticSensors.isEmpty()) {
          sensorManager.registerListener(this, accelerometers.iterator().next(),
                                         SensorManager.SENSOR_DELAY_NORMAL);
          sensorManager.registerListener(this, magneticSensors.iterator().next(),
                                         SensorManager.SENSOR_DELAY_NORMAL);
        }
      }
    }
  }

  private void stopListening() {
    Context context = _context.get();
    if (context != null) {
      SensorManager sensorManager = (SensorManager)context.getSystemService(Context.SENSOR_SERVICE);
      if (sensorManager != null) {
        List<Sensor> accelerometers = sensorManager.getSensorList(Sensor.TYPE_ACCELEROMETER);
        List<Sensor> magneticSensors = sensorManager.getSensorList(Sensor.TYPE_MAGNETIC_FIELD);
        if (accelerometers != null) {
          for (Sensor sensor: accelerometers) {
            sensorManager.unregisterListener(this, sensor);
          }
        }
        if (magneticSensors != null) {
          for (Sensor sensor: magneticSensors) {
            sensorManager.unregisterListener(this, sensor);
          }
        }
      }
    }
    _orientation = Orientation.UNDEFINED;
    _magnetic = null;
    _gravity = null;
  }

  private void fireOrientationChanged() {
    for (OrientationChangeListener listener: getListeners()) {
      listener.onOrientationChanged(_orientation);
    }
  }

  @Override
  public void onSensorChanged(SensorEvent event) {
    if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
      _gravity = event.values;
    }
    else if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
      _magnetic = event.values;
    }
    update();
  }

  private void update() {
    if (_gravity == null || _magnetic == null) {
      return;
    }
    if (SensorManager.getRotationMatrix(_rotation, _inclination, _gravity, _magnetic)) {
      float[] vector = new float[4];
      Matrix.multiplyMV(vector, 0, _rotation, 0, new float[] { 0, 0, 1, 0 }, 0);
      float c = vector[0];
      switch (_orientation) {
        case UNDEFINED: {
          if (c > .5) {
            _orientation = Orientation.LANDSCAPE_LEFT;
            fireOrientationChanged();
          }
          else if (c < -.5) {
            _orientation = Orientation.LANDSCAPE_RIGHT;
            fireOrientationChanged();
          }
          else {
            _orientation = Orientation.PORTRAIT;
            fireOrientationChanged();
          }
          break;
        }
        case PORTRAIT: {
          if (c > .6) {
            _orientation = Orientation.LANDSCAPE_LEFT;
            fireOrientationChanged();
          }
          else if (c < -.6) {
            _orientation = Orientation.LANDSCAPE_RIGHT;
            fireOrientationChanged();
          }
          break;
        }
        case LANDSCAPE_LEFT: {
          if (c < .4) {
            if (c < -.5) {
              _orientation = Orientation.LANDSCAPE_RIGHT;
              fireOrientationChanged();
            }
            else {
              _orientation = Orientation.PORTRAIT;
              fireOrientationChanged();
            }
          }
          break;
        }
        case LANDSCAPE_RIGHT: {
          if (c > -.4) {
            if (c > .5) {
              _orientation = Orientation.LANDSCAPE_LEFT;
              fireOrientationChanged();
            }
            else {
              _orientation = Orientation.PORTRAIT;
              fireOrientationChanged();
            }
          }
          break;
        }
      }
    }
  }

  @Override
  public void onAccuracyChanged(Sensor sensor, int i) {}

}

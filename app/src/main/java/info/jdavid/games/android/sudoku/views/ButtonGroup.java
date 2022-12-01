package info.jdavid.games.android.sudoku.views;

import java.util.Vector;

import android.widget.CompoundButton;
import android.widget.RadioButton;

public class ButtonGroup implements CompoundButton.OnCheckedChangeListener {

  protected Vector<CompoundButton> _buttons = new Vector<CompoundButton>();
  protected CompoundButton _selection = null;

  public ButtonGroup() {}

  public void add(CompoundButton button) {
    if (button == null) {
      return;
    }
    _buttons.addElement(button);
    if (button.isChecked()) {
      if (_selection == null) {
        _selection = button;
      }
      else {
        button.setChecked(false);
      }
    }
    button.setOnCheckedChangeListener(this);
  }

  public void remove(RadioButton button) {
    if (button == null) {
      return;
    }
    _buttons.removeElement(button);
    if (button == _selection) {
      _selection = null;
    }
    button.setOnCheckedChangeListener(null);
  }

  public CompoundButton getSelectedButton() {
    return _selection;
  }

  @Override
  public void onCheckedChanged(CompoundButton button, boolean checked) {
    if (checked) {
      if (_selection != null) {
        _selection.setChecked(false);
      }
      _selection = button;
    }
  }

}

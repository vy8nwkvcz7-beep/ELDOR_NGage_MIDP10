// Reconstruction of aI.class behavior, prepared for MIDP 1.0 port.
// This is not yet wired into aJ.class.

import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.List;
import java.util.Vector;

final class aI implements CommandListener {
    private Display display;
    private final aJ owner;
    private final List list;
    private final Vector values;

    aI(aJ owner, List list, Vector values) {
        this.owner = owner;
        this.list = list;
        this.values = values;
    }

    public final void commandAction(Command command, Displayable screen) {
        if (command == List.SELECT_COMMAND || command.getCommandType() == Command.OK) {
            int index = list.getSelectedIndex();
            if (index >= 0 && index < values.size()) {
                try {
                    owner.t.setString(owner.t.getString() + (String) values.elementAt(index));
                } catch (Exception ignored) {
                }
            }
            showEditor();
            return;
        }

        if (command.getCommandType() == Command.BACK) {
            showEditor();
        }
    }

    private void showEditor() {
        display = Display.getDisplay(aJ.b(owner).a);
        display.setCurrent(owner.s);
    }
}

// Reconstructed MIDP 1.0 replacement for the picker path in aJ.
// Target method:
// private void a(int, String, String, String, String, String, Vector, int)
//
// Required field change in aJ:
// OLD: private javax.microedition.lcdui.Form bd;
// NEW: private javax.microedition.lcdui.List bd;

private void a(int mode,
               String title,
               String initialText,
               String okLabel,
               String backLabel,
               String pickerLabel,
               java.util.Vector items,
               int unused) {

    this.hi = mode;

    javax.microedition.lcdui.Display display =
        javax.microedition.lcdui.Display.getDisplay(this.km.a);

    // Main editor screen.
    this.s = new javax.microedition.lcdui.Form(title);
    this.t = new javax.microedition.lcdui.TextField(
        "",
        initialText,
        200,
        javax.microedition.lcdui.TextField.ANY
    );

    this.s.append(this.t);
    this.s.addCommand(new javax.microedition.lcdui.Command(
        okLabel,
        javax.microedition.lcdui.Command.OK,
        0
    ));
    this.s.addCommand(new javax.microedition.lcdui.Command(
        backLabel,
        javax.microedition.lcdui.Command.BACK,
        0
    ));
    this.s.addCommand(new javax.microedition.lcdui.Command(
        pickerLabel,
        javax.microedition.lcdui.Command.ITEM,
        0
    ));
    this.s.setCommandListener(this);

    // MIDP 1.0 picker. Replaces clickable ImageItem objects.
    this.bd = new javax.microedition.lcdui.List(
        "",
        javax.microedition.lcdui.List.IMPLICIT
    );

    java.util.Vector pickerValues = new java.util.Vector();

    if (items != null) {
        for (int i = 0; i < items.size(); i++) {
            Object obj = items.elementAt(i);

            if (obj instanceof be) {
                be entry = (be) obj;
                this.bd.append(entry.a, entry.b);
                pickerValues.addElement(entry.a);
            } else if (obj instanceof bB) {
                bB entry = (bB) obj;
                this.bd.append(entry.a, entry.b);
                pickerValues.addElement(entry.a);
            }
        }
    }

    aI pickerHandler = new aI(this, this.bd, pickerValues);

    this.bd.addCommand(new javax.microedition.lcdui.Command(
        backLabel,
        javax.microedition.lcdui.Command.BACK,
        0
    ));
    this.bd.setCommandListener(pickerHandler);

    display.setCurrent(this.s);
}

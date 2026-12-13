package com.gmodvr.flat;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/* JADX INFO: loaded from: classes.dex */
final class TouchLayout {
    static final int COLORIZE = 4096;
    static final int HIDE = 1;
    static final String JOYSTICK_BASE_DEFAULT = "vgui/touch/joystick_base";
    static final String JOYSTICK_BASE_SETTING = "touch_joystick_base_texture";
    static final String JOYSTICK_KNOB_DEFAULT = "vgui/touch/joystick_knob";
    static final String JOYSTICK_KNOB_SETTING = "touch_joystick_knob_texture";
    static final int MORE = 8192;
    static final String MORE_CLOSE_DEFAULT = "vgui/touch/sb_xg";
    static final String MORE_CLOSE_SETTING = "touch_more_close_texture";
    static final String MORE_COMMAND = "gmod_touch_more";
    private static final int NOEDIT = 2;
    private static final int RUNTIME_FLAGS = 19460;
    final float screenAspect;
    boolean snap;
    final List<Button> buttons = new ArrayList();
    private final List<Line> lines = new ArrayList();
    int gridCount = 50;
    String moreCloseTexture = MORE_CLOSE_DEFAULT;
    String joystickBaseTexture = JOYSTICK_BASE_DEFAULT;
    String joystickKnobTexture = JOYSTICK_KNOB_DEFAULT;

    public static final class Button {
        float aspect;
        String command;
        int flags;
        final String name;
        String texture;
        float x1;
        float x2;
        float y1;
        float y2;
        int r = 255;
        int g = 255;
        int b = 255;
        int a = 255;

        public Button(String str, String str2, String str3) {
            this.name = str;
            this.texture = str2;
            this.command = str3;
        }

        public boolean zone() {
            return this.texture.isEmpty();
        }

        public boolean hidden() {
            return (this.flags & 1) != 0;
        }

        public boolean moreButton() {
            return this.command.equalsIgnoreCase(TouchLayout.MORE_COMMAND);
        }

        public boolean canBeInMore() {
            return (zone() || moreButton() || this.command.equals("_move") || this.command.equals("_look") || (this.flags & 2) != 0) ? false : true;
        }

        public boolean inMore() {
            return (this.flags & 8192) != 0 && canBeInMore();
        }

        public float width() {
            return this.x2 - this.x1;
        }

        public float height() {
            return this.y2 - this.y1;
        }

        public int color() {
            return (this.r << 16) | (-16777216) | (this.g << 8) | this.b;
        }

        public void color(int i) {
            this.r = (i >>> 16) & 255;
            this.g = (i >>> 8) & 255;
            this.b = i & 255;
            this.flags |= 4096;
        }

        public String label() {
            String str = this.name;
            str.hashCode();
            switch (str) {
                case "attack":
                    return "Fire";
                case "attack2":
                    return "Secondary fire";
                case "spawnmenu":
                    return "Spawn menu";
                case "contextmenu":
                    return "Context menu";
                case "lastinv":
                    return "Last weapon";
                case "duck":
                    return "Crouch";
                case "edit":
                    return "Layout editor";
                case "look":
                    return "Look zone";
                case "more":
                    return "⋯ menu";
                case "move":
                    return "Move zone";
                case "score":
                    return "Scoreboard";
                case "speed":
                    return "Sprint";
                case "voice":
                    return "Voice chat";
                case "thirdperson":
                    return "Third person";
                case "invnext":
                    return "Next weapon";
                case "invprev":
                    return "Previous weapon";
                default:
                    if (this.name.startsWith("custom_")) {
                        return "Custom button " + this.name.substring(7);
                    }
                    return Character.toUpperCase(this.name.charAt(0)) + this.name.substring(1);
            }
        }

        public String cfg() {
            return String.format(Locale.ROOT, "touch_addbutton %s %s %s %.6f %.6f %.6f %.6f %d %d %d %d %d %.6f", TouchLayout.quote(this.name), TouchLayout.quote(this.texture), TouchLayout.quote(this.command), Float.valueOf(this.x1), Float.valueOf(this.y1), Float.valueOf(this.x2), Float.valueOf(this.y2), Integer.valueOf(this.r), Integer.valueOf(this.g), Integer.valueOf(this.b), Integer.valueOf(this.a), Integer.valueOf(this.flags & (-19461)), Float.valueOf(this.aspect));
        }
    }

    public static final class Line {
        final Button button;
        final String text;

        public Line(String str, Button button) {
            this.text = str;
            this.button = button;
        }
    }

    private TouchLayout(float f) {
        this.screenAspect = f;
    }

    public static TouchLayout parse(String str, float f) throws IOException {
        int i;
        int i2;
        boolean z;
        Button button;
        if (Float.isFinite(f)) {
            boolean z2 = false;
            if (f > 0.0f) {
                TouchLayout touchLayout = new TouchLayout(f);
                String[] strArrSplit = str.split("\\R");
                int length = strArrSplit.length;
                int i3 = 0;
                int i4 = 0;
                while (true) {
                    i = 2;
                    i2 = 1;
                    if (i4 >= length) {
                        break;
                    }
                    List<String> list = tokens(strArrSplit[i4]);
                    if (!list.isEmpty()) {
                        if (list.get(0).equals(MORE_CLOSE_SETTING)) {
                            touchLayout.moreCloseTexture = material(list, "⋯ menu X icon");
                        }
                        if (list.get(0).equals(JOYSTICK_BASE_SETTING)) {
                            touchLayout.joystickBaseTexture = material(list, "joystick ring");
                        }
                        if (list.get(0).equals(JOYSTICK_KNOB_SETTING)) {
                            touchLayout.joystickKnobTexture = material(list, "joystick knob");
                        }
                        if (list.size() >= 2) {
                            if (list.get(0).equals("touch_grid_count")) {
                                touchLayout.gridCount = Math.max(2, integer(list.get(1)));
                            }
                            if (list.get(0).equals("touch_grid_enable")) {
                                touchLayout.snap = integer(list.get(1)) != 0;
                            }
                        }
                    }
                    i4++;
                }
                String[] strArrSplit2 = str.split("\\R");
                int length2 = strArrSplit2.length;
                int i5 = 0;
                while (i5 < length2) {
                    String str2 = strArrSplit2[i5];
                    List<String> list2 = tokens(str2);
                    if (list2.isEmpty() || !list2.get(i3).equals("touch_addbutton")) {
                        z = z2;
                        button = null;
                    } else {
                        if (list2.size() < 8 || list2.get(i2).isEmpty()) {
                            throw new IOException("Invalid touch button in the saved layout.");
                        }
                        Button button2 = new Button(list2.get(i2), list2.get(i), list2.get(3));
                        float fNumber = number(list2.get(4));
                        float fNumber2 = number(list2.get(5));
                        float fNumber3 = number(list2.get(6));
                        float fNumber4 = number(list2.get(7));
                        if (fNumber3 <= fNumber || fNumber4 <= fNumber2) {
                            throw new IOException("Invalid bounds for " + button2.name + ".");
                        }
                        if (list2.size() >= 12) {
                            button2.r = channel(list2.get(8));
                            button2.g = channel(list2.get(9));
                            button2.b = channel(list2.get(10));
                            button2.a = channel(list2.get(11));
                        }
                        if (list2.size() >= 13) {
                            button2.flags = integer(list2.get(12)) & (-19461);
                        }
                        float fNumber5 = list2.size() >= 14 ? number(list2.get(13)) : 1.0f;
                        z = false;
                        if (fNumber5 <= 0.0f) {
                            throw new IOException("Invalid aspect for " + button2.name + ".");
                        }
                        if (!button2.zone()) {
                            fNumber4 = fNumber2 + ((fNumber3 - fNumber) * f * fNumber5);
                        }
                        touchLayout.rect(button2, fNumber, fNumber2, fNumber3 - fNumber, fNumber4 - fNumber2);
                        if (touchLayout.find(button2.name) != null) {
                            throw new IOException("Duplicate touch button " + button2.name + ".");
                        }
                        touchLayout.buttons.add(button2);
                        button = button2;
                    }
                    touchLayout.lines.add(new Line(str2, button));
                    i5++;
                    z2 = z;
                    i3 = 0;
                    i = 2;
                    i2 = 1;
                }
                if (touchLayout.buttons.isEmpty()) {
                    throw new IOException("The saved layout has no touch controls.");
                }
                touchLayout.migrateMore();
                return touchLayout;
            }
        }
        throw new IOException("Invalid preview dimensions.");
    }

    private void migrateMore() {
        Button buttonFind = find("more");
        if (buttonFind == null || !buttonFind.moreButton()) {
            return;
        }
        if (buttonFind.texture.equals(MORE_CLOSE_DEFAULT)) {
            buttonFind.texture = "vgui/touch/sb_menuplus";
        }
        int i = buttonFind.flags;
        if ((i & 8192) != 0) {
            return;
        }
        buttonFind.flags = i | 8192;
        String[] strArr = {"console", "kill", "cleanup", "thirdperson"};
        String[] strArr2 = {"toggleconsole", "kill", "gmod_cleanup", "gmod_touch_thirdperson"};
        float[] fArr = {0.7f, 0.76f, 0.82f, 0.88f};
        for (int i2 = 0; i2 < 4; i2++) {
            Button buttonFind2 = find(strArr[i2]);
            if (buttonFind2 != null && buttonFind2.command.equalsIgnoreCase(strArr2[i2]) && (buttonFind2.hidden() || (Math.abs(buttonFind2.x1 - fArr[i2]) < 0.002f && buttonFind2.y1 < 0.002f))) {
                buttonFind2.flags = (buttonFind2.flags | 8192) & (-2);
            }
        }
    }

    public boolean placeSprintForJoystick(boolean z) {
        float[][] fArr = {new float[]{0.1f, 0.755556f, 0.18f}, new float[]{0.12f, 0.75f, 0.2f}};
        float[] fArr2 = {0.72f, 0.589f, 0.8f};
        Button buttonFind = find("speed");
        if (buttonFind == null || !buttonFind.command.equalsIgnoreCase("+speed") || buttonFind.hidden() || buttonFind.inMore()) {
            return false;
        }
        float[] fArr3 = (z || !at(buttonFind, fArr2)) ? null : fArr[0];
        for (int i = 0; i < 2; i++) {
            float[] fArr4 = fArr[i];
            if (z && at(buttonFind, fArr4)) {
                fArr3 = fArr2;
            }
        }
        if (fArr3 == null) {
            return false;
        }
        float f = fArr3[0];
        float f2 = fArr3[1];
        float f3 = fArr3[2];
        float fHeight = ((buttonFind.height() * (f3 - f)) / buttonFind.width()) + f2;
        for (Button button : this.buttons) {
            if (button != buttonFind && !button.zone() && !button.hidden() && !button.inMore() && button.x1 < f3 - 0.001f && button.x2 > f + 0.001f && button.y1 < fHeight - 0.001f && button.y2 > 0.001f + f2) {
                return false;
            }
        }
        buttonFind.x1 = f;
        buttonFind.y1 = f2;
        buttonFind.x2 = f3;
        buttonFind.y2 = fHeight;
        return true;
    }

    private static boolean at(Button button, float[] fArr) {
        return Math.abs(button.x1 - fArr[0]) < 0.002f && Math.abs(button.y1 - fArr[1]) < 0.002f && Math.abs(button.x2 - fArr[2]) < 0.002f;
    }

    public static float[] stickRest(float f, float f2, float f3, float f4, float f5, float f6) {
        float fMin = Math.min(f5, f6);
        float f7 = (f + f3) / 2.0f;
        float f8 = 0.36f * fMin;
        return new float[]{f7 < f5 / 2.0f ? Math.min(f + f8, f7) : Math.max(f3 - f8, f7), Math.max(f4 - (fMin * 0.38f), (f2 + f4) / 2.0f), Math.min(0.15f * fMin, Math.min(f3 - f, f4 - f2) * 0.48f)};
    }

    public Button joystickZone() {
        for (Button button : this.buttons) {
            if (button.command.equals("_move")) {
                return button;
            }
        }
        return null;
    }

    public boolean customKnob() {
        return !this.joystickKnobTexture.equals(JOYSTICK_KNOB_DEFAULT);
    }

    public Button moreAnchor() {
        for (Button button : this.buttons) {
            if (button.moreButton() && !button.hidden()) {
                return button;
            }
        }
        return null;
    }

    public List<Button> arrangeMore() {
        return arrangeMore(null);
    }

    public List<Button> arrangeMore(Button button) {
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        Button buttonMoreAnchor = moreAnchor();
        if (buttonMoreAnchor == null) {
            return arrayList;
        }
        for (Button button2 : this.buttons) {
            if (button2.inMore() && !button2.hidden()) {
                if (button2 != button) {
                    arrayList2.add(button2);
                }
            }
        }
        float fWidth = buttonMoreAnchor.width();
        float fHeight = buttonMoreAnchor.height();
        float f = buttonMoreAnchor.x1;
        float f2 = buttonMoreAnchor.x2;
        int i = 0;
        boolean z = f + f2 > 1.0f;
        float f3 = buttonMoreAnchor.y1;
        float f4 = buttonMoreAnchor.y2;
        boolean z2 = f3 + f4 < 1.0f;
        if (!z) {
            f = 1.0f - f2;
        }
        if (z2) {
            f3 = 1.0f - f4;
        }
        int i2 = (int) ((f / fWidth) + 0.001f);
        int i3 = ((int) ((f3 / fHeight) + 0.001f)) + 1;
        int size = arrayList2.size();
        int iMax = Math.max(1, Math.min(i2, Math.max(1, (int) ((0.5f / fWidth) + 0.001f))));
        if (i2 > 0 && ((size + iMax) - 1) / iMax > i3) {
            iMax = Math.min(i2, ((size + i3) - 1) / i3);
        }
        while (i < size && i2 > 0) {
            int i4 = i / iMax;
            int i5 = i % iMax;
            int iMin = Math.min(iMax, size - (i4 * iMax));
            if (i4 >= i3) {
                break;
            }
            int i6 = z ? iMin - i5 : i5 + 1;
            Button button3 = (Button) arrayList2.get(i);
            ArrayList arrayList3 = arrayList2;
            float f5 = z ? buttonMoreAnchor.x1 - (i6 * fWidth) : buttonMoreAnchor.x2 + ((i6 - 1) * fWidth);
            button3.x1 = f5;
            float f6 = buttonMoreAnchor.y1;
            float f7 = i4 * fHeight;
            float f8 = z2 ? f6 + f7 : f6 - f7;
            button3.y1 = f8;
            button3.x2 = f5 + fWidth;
            button3.y2 = f8 + fHeight;
            button3.aspect = buttonMoreAnchor.aspect;
            arrayList.add(button3);
            i++;
            arrayList2 = arrayList3;
        }
        return arrayList;
    }

    public boolean coveredByMore(Button button, List<Button> list) {
        if (button != moreAnchor() && !button.inMore() && !button.command.equals("_move") && !button.command.equals("_look") && (button.flags & 2) == 0) {
            for (Button button2 : list) {
                if (button.x1 < button2.x2 - 0.001f && button.x2 > button2.x1 + 0.001f && button.y1 < button2.y2 - 0.001f && button.y2 > button2.y1 + 0.001f) {
                    return true;
                }
            }
        }
        return false;
    }

    public float[] moreArea(List<Button> list) {
        Button buttonMoreAnchor = moreAnchor();
        if (buttonMoreAnchor == null) {
            return null;
        }
        float[] fArr = {buttonMoreAnchor.x1, buttonMoreAnchor.y1, buttonMoreAnchor.x2, buttonMoreAnchor.y2};
        for (Button button : list) {
            fArr[0] = Math.min(fArr[0], button.x1);
            fArr[1] = Math.min(fArr[1], button.y1);
            fArr[2] = Math.max(fArr[2], button.x2);
            fArr[3] = Math.max(fArr[3], button.y2);
        }
        return fArr;
    }

    public boolean overMore(Button button, float f, float f2) {
        Button buttonMoreAnchor = moreAnchor();
        return buttonMoreAnchor != null && !button.inMore() && button.canBeInMore() && f > buttonMoreAnchor.x1 && f < buttonMoreAnchor.x2 && f2 > buttonMoreAnchor.y1 && f2 < buttonMoreAnchor.y2;
    }

    public boolean dropMore(Button button, float f, float f2, boolean z) {
        if (overMore(button, f, f2)) {
            return setInMore(button, true);
        }
        if (!button.inMore()) {
            return false;
        }
        float[] fArrMoreArea = z ? moreArea(arrangeMore(button)) : null;
        if (fArrMoreArea != null && f > fArrMoreArea[0] && f < fArrMoreArea[2] && f2 > fArrMoreArea[1] && f2 < fArrMoreArea[3]) {
            arrangeMore();
            return false;
        }
        return setInMore(button, false);
    }

    /* JADX WARN: Code duplicated, block: B:20:0x004e A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:21:0x0050  */
    public boolean setInMore(Button button, boolean z) {
        if (!button.canBeInMore()) {
            return false;
        }
        if (z) {
            int i = button.flags;
            if ((i & 8192) == 0) {
                button.flags = (i | 8192) & (-2);
                this.buttons.remove(button);
                this.buttons.add(button);
                Line line = null;
                for (Line line2 : this.lines) {
                    if (line2.button == button) {
                        line = line2;
                    }
                }
                this.lines.remove(line);
                List<Line> list = this.lines;
                if (line == null) {
                    line = new Line("", button);
                }
                list.add(line);
            } else if (!z) {
                button.flags &= -8193;
            }
        } else if (!z) {
            button.flags &= -8193;
        }
        arrangeMore();
        return true;
    }

    public Button find(String str) {
        for (Button button : this.buttons) {
            if (button.name.equals(str)) {
                return button;
            }
        }
        return null;
    }

    /* JADX WARN: Code duplicated, block: B:10:0x0069 A[PHI: r7 r8 r9 r10
      0x0069: PHI (r7v2 float) = (r7v1 float), (r7v11 float) binds: [B:3:0x0028, B:8:0x0064] A[DONT_GENERATE, DONT_INLINE]
      0x0069: PHI (r8v2 float) = (r8v1 float), (r8v10 float) binds: [B:3:0x0028, B:8:0x0064] A[DONT_GENERATE, DONT_INLINE]
      0x0069: PHI (r9v3 float) = (r9v2 float), (r9v8 float) binds: [B:3:0x0028, B:8:0x0064] A[DONT_GENERATE, DONT_INLINE]
      0x0069: PHI (r10v3 float) = (r10v2 float), (r10v9 float) binds: [B:3:0x0028, B:8:0x0064] A[DONT_GENERATE, DONT_INLINE]] */
    public void rect(Button button, float f, float f2, float f3, float f4) {
        float f5 = 2.0f / this.gridCount;
        float f6 = 1.0f;
        float fMin = Math.min(1.0f, this.screenAspect * f5);
        float fClamp = clamp(f3, f5, 1.0f);
        float fClamp2 = clamp(f4, fMin, 1.0f);
        float fClamp3 = clamp(f, 0.0f, 1.0f - fClamp);
        float fClamp4 = clamp(f2, 0.0f, 1.0f - fClamp2);
        float f7 = fClamp + fClamp3;
        float fRound = fClamp2 + fClamp4;
        if (this.snap) {
            float fRound2 = Math.round(fClamp3 * this.gridCount);
            int i = this.gridCount;
            fClamp3 = fRound2 / i;
            float fRound3 = Math.round(f7 * i);
            int i2 = this.gridCount;
            f7 = fRound3 / i2;
            float f8 = i2 / this.screenAspect;
            fClamp4 = Math.round(fClamp4 * f8) / f8;
            fRound = Math.round(fRound * f8) / f8;
            if (fRound > 1.0f) {
                float fFloor = ((float) Math.floor(f8)) / f8;
                fClamp4 -= fRound - fFloor;
                fRound = fFloor;
            }
            if (f7 > 1.0f) {
                fClamp3 -= f7 - 1.0f;
            } else {
                f6 = f7;
            }
        } else {
            f6 = f7;
        }
        button.x1 = Math.max(0.0f, fClamp3);
        button.y1 = Math.max(0.0f, fClamp4);
        button.x2 = f6;
        button.y2 = fRound;
        button.aspect = button.height() / (button.width() * this.screenAspect);
    }

    public void mergeCustom(List<CustomButtons.Entry> list, Map<String, String> map) {
        final HashSet hashSet = new HashSet();
        int iLastSlot = CustomButtons.lastSlot(list);
        for (CustomButtons.Entry entry : list) {
            String strButtonName = entry.buttonName();
            hashSet.add(strButtonName);
            Button buttonFind = find(strButtonName);
            if (buttonFind == null) {
                buttonFind = new Button(strButtonName, map.get(strButtonName), entry.command());
                buttonFind.a = 155;
                float[] fArrSlotRect = CustomButtons.slotRect(entry.slot, iLastSlot);
                float f = fArrSlotRect[0];
                float f2 = fArrSlotRect[1];
                float f3 = fArrSlotRect[2];
                rect(buttonFind, f, f2, f3 - f, (f3 - f) * this.screenAspect);
                this.buttons.add(buttonFind);
                this.lines.add(new Line("", buttonFind));
            }
            buttonFind.command = entry.command();
            buttonFind.texture = map.get(strButtonName);
        }
        this.buttons.removeIf(new Predicate() { // from class: com.gmodvr.flat.TouchLayout$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return TouchLayout.lambda$mergeCustom$0(hashSet, (TouchLayout.Button) obj);
            }
        });
        this.lines.removeIf(new Predicate() { // from class: com.gmodvr.flat.TouchLayout$$ExternalSyntheticLambda1
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return this.f$0.lambda$mergeCustom$1((TouchLayout.Line) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$mergeCustom$0(Set set, Button button) {
        return button.name.startsWith("custom_") && !set.contains(button.name);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$mergeCustom$1(Line line) {
        Button button = line.button;
        return (button == null || this.buttons.contains(button)) ? false : true;
    }

    public void reset(TouchLayout touchLayout, List<CustomButtons.Entry> list, Map<String, String> map) {
        this.moreCloseTexture = touchLayout.moreCloseTexture;
        this.joystickBaseTexture = touchLayout.joystickBaseTexture;
        this.joystickKnobTexture = touchLayout.joystickKnobTexture;
        this.lines.removeIf(new Predicate() { // from class: com.gmodvr.flat.TouchLayout$$ExternalSyntheticLambda2
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return TouchLayout.lambda$reset$2((TouchLayout.Line) obj);
            }
        });
        this.buttons.clear();
        for (Button button : touchLayout.buttons) {
            rect(button, button.x1, button.y1, button.width(), button.height());
            this.buttons.add(button);
            this.lines.add(new Line("", button));
        }
        mergeCustom(list, map);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$reset$2(Line line) {
        return line.button != null;
    }

    public String cfg(String str) {
        StringBuilder sb = new StringBuilder("// Saved by the launcher control layout editor.\n");
        sb.append("touch_config_file ");
        sb.append(quote(str));
        sb.append('\n');
        sb.append("touch_grid_count ");
        sb.append(this.gridCount);
        sb.append('\n');
        sb.append("touch_grid_enable ");
        sb.append(this.snap ? 1 : 0);
        sb.append('\n');
        if (!this.moreCloseTexture.equals(MORE_CLOSE_DEFAULT)) {
            sb.append(MORE_CLOSE_SETTING);
            sb.append(' ');
            sb.append(quote(this.moreCloseTexture));
            sb.append('\n');
        }
        if (!this.joystickBaseTexture.equals(JOYSTICK_BASE_DEFAULT)) {
            sb.append(JOYSTICK_BASE_SETTING);
            sb.append(' ');
            sb.append(quote(this.joystickBaseTexture));
            sb.append('\n');
        }
        if (!this.joystickKnobTexture.equals(JOYSTICK_KNOB_DEFAULT)) {
            sb.append(JOYSTICK_KNOB_SETTING);
            sb.append(' ');
            sb.append(quote(this.joystickKnobTexture));
            sb.append('\n');
        }
        for (Line line : this.lines) {
            List<String> list = tokens(line.text);
            if (list.isEmpty() || (!list.get(0).equals("touch_config_file") && !list.get(0).equals("touch_grid_count") && !list.get(0).equals("touch_grid_enable") && !materialSetting(list.get(0)))) {
                Button button = line.button;
                sb.append(button != null ? button.cfg() : line.text);
                sb.append('\n');
            }
        }
        return sb.toString();
    }

    public static String profileFile(String str) {
        String str2 = "touch.cfg";
        for (String str3 : str.split("\\R")) {
            List<String> list = tokens(str3);
            if (list.size() >= 2 && list.get(0).equals("touch_config_file")) {
                str2 = list.get(1);
            }
        }
        return (!str2.matches("[A-Za-z0-9_.-]+\\.cfg") || str2.contains("..")) ? "touch.cfg" : str2;
    }

    public static List<String> tokens(String str) {
        ArrayList arrayList = new ArrayList();
        int i = 0;
        while (i < str.length()) {
            while (i < str.length() && Character.isWhitespace(str.charAt(i))) {
                i++;
            }
            if (i == str.length() || str.startsWith("//", i)) {
                break;
            }
            StringBuilder sb = new StringBuilder();
            boolean z = str.charAt(i) == '\"';
            if (z) {
                i++;
            }
            while (i < str.length()) {
                int i2 = i + 1;
                char cCharAt = str.charAt(i);
                if ((z && cCharAt == '\"') || (!z && (Character.isWhitespace(cCharAt) || cCharAt == ';'))) {
                    i = i2;
                    break;
                }
                if (z && cCharAt == '\\' && i2 < str.length() && str.charAt(i2) == '\"') {
                    i += 2;
                    cCharAt = str.charAt(i2);
                } else {
                    i = i2;
                }
                sb.append(cCharAt);
            }
            arrayList.add(sb.toString());
        }
        return arrayList;
    }

    public static boolean materialSetting(String str) {
        return str.equals(MORE_CLOSE_SETTING) || str.equals(JOYSTICK_BASE_SETTING) || str.equals(JOYSTICK_KNOB_SETTING);
    }

    private static String material(List<String> list, String str) throws IOException {
        if (list.size() != 2 || list.get(1).length() > 255 || !list.get(1).matches("[A-Za-z0-9_-]+(?:/[A-Za-z0-9_-]+)*")) {
            throw new IOException("Invalid " + str + " material.");
        }
        return list.get(1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String quote(String str) {
        return "\"" + str.replace("\"", "\\\"") + "\"";
    }

    private static float clamp(float f, float f2, float f3) {
        return Math.max(f2, Math.min(f3, f));
    }

    private static float number(String str) throws IOException {
        try {
            float f = Float.parseFloat(str);
            if (Float.isFinite(f)) {
                return f;
            }
        } catch (NumberFormatException unused) {
        }
        throw new IOException("Invalid number in the saved layout.");
    }

    private static int integer(String str) throws IOException {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            throw new IOException("Invalid number in the saved layout.", e);
        }
    }

    private static int channel(String str) throws IOException {
        return Math.max(0, Math.min(255, integer(str)));
    }
}

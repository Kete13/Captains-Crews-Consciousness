package kete.fo;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CoreUITabId;
import com.fs.starfarer.api.campaign.CustomUIPanelPlugin;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.CustomPanelAPI;
import com.fs.starfarer.api.ui.PositionAPI;
import com.fs.starfarer.api.ui.UIPanelAPI;
import java.util.List;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

/**
 * Opens the AI core window over the Fleet or Refit screen. One at a time. It closes itself on Escape, a click outside it,
 * its Close button, a change of screen, or when the ship leaves the fleet. Closing is done from a script, not from inside
 * the window's own input handling, so the screen's component list is never changed while it is being walked.
 */
final class AiCorePopup {
    private static AiCorePopup current;

    private final UIPanelAPI parent;
    private final FleetMemberAPI member;
    private final CoreUITabId tab;
    private CustomPanelAPI popup;
    private AiCoreView view;
    private boolean closeRequested, closed;
    private String reason = "requested";
    private float age;

    private AiCorePopup(UIPanelAPI parent, FleetMemberAPI member, CoreUITabId tab) { this.parent = parent; this.member = member; this.tab = tab; }

    static boolean isOpen() { return current != null; }

    static void closeCurrent() { if (current != null) current.close(); }

    /** Opens the window for this ship on the given root panel. Returns false when it could not (already open, no panel, no ship). */
    static boolean open(UIPanelAPI parent, FleetMemberAPI member, Runnable changed) {
        if (current != null || parent == null || member == null || Global.getSector() == null) return false;
        AiCorePopup next = new AiCorePopup(parent, member, Global.getSector().getCampaignUI().getCurrentCoreTab());
        try {
            float width = Math.min(900, Global.getSettings().getScreenWidth() - 80), height = Math.min(640, Global.getSettings().getScreenHeight() - 120);
            next.popup = Global.getSettings().createCustom(width, height, next.new Backdrop());
            parent.addComponent(next.popup).inMid();
            parent.bringComponentToTop(next.popup);
            next.view = new AiCoreView(next.popup, member, changed, new Runnable() { public void run() { next.closeRequested = true; } });
            next.view.initialise();
            current = next;
            Global.getSector().addTransientScript(next.new Closer());
            return true;
        } catch (Throwable failure) {
            Safe.fail("AiCorePopup.open", failure);
            next.remove();
            return false;
        }
    }

    private void close() { closeRequested = true; remove(); }

    private void log(String why) { Global.getLogger(AiCorePopup.class).info("AI core window for " + member.getShipName() + " closed: " + why + " (open " + Math.round(age * 100) / 100f + "s)"); }

    private void remove() {
        if (closed) return;
        closed = true;
        try { if (view != null) view.dispose(); if (popup != null) parent.removeComponent(popup); } catch (RuntimeException ignored) {}
        view = null; popup = null;
        if (current == this) current = null;
    }

    /** Watches the screen each frame and takes the window down when it should go. */
    private final class Closer implements EveryFrameScript {
        public boolean isDone() { return closed; }
        public boolean runWhilePaused() { return true; }
        public void advance(float amount) {
            try {
                if (closed) return;
                age += amount > 0 ? amount : 1f / 60f;
                CoreUITabId now = Global.getSector() == null ? null : Global.getSector().getCampaignUI().getCurrentCoreTab();
                if (closeRequested) { log(reason); remove(); return; }
                if (now != tab) { log("screen changed from " + tab + " to " + now); remove(); return; }
                if (Plugin.member(member.getId()) == null) { log("ship left the fleet"); remove(); return; }
                // The screen under the window may re-sort its children; keep the window on top every frame.
                if (popup != null) parent.bringComponentToTop(popup);
            } catch (Throwable failure) { Safe.fail("AiCorePopup.Closer", failure); remove(); }
        }
    }

    /** A dimmed screen behind the window; it takes all input, and a click outside the window closes it. */
    private final class Backdrop implements CustomUIPanelPlugin {
        private PositionAPI position;
        public void positionChanged(PositionAPI p) { position = p; }
        public void advance(float amount) {}
        public void renderBelow(float alpha) {
            if (position == null) return;
            GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
            try {
                GL11.glDisable(GL11.GL_TEXTURE_2D); GL11.glEnable(GL11.GL_BLEND); GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                GL11.glColor4f(0, 0, 0, .55f * alpha); GL11.glRectf(0, 0, Global.getSettings().getScreenWidth(), Global.getSettings().getScreenHeight());
                GL11.glColor4f(.015f, .025f, .03f, .98f * alpha); GL11.glRectf(position.getX(), position.getY(), position.getX() + position.getWidth(), position.getY() + position.getHeight());
            } finally { GL11.glPopAttrib(); }
        }
        public void render(float alpha) {}
        public void processInput(List<InputEventAPI> events) {
            for (InputEventAPI event : events) {
                if (event.isConsumed()) continue;
                if (event.isKeyUpEvent() && event.getEventValue() == Keyboard.KEY_ESCAPE) { reason = "Escape"; closeRequested = true; event.consume(); continue; }
                if (event.isKeyboardEvent()) event.consume();
                else if (event.isMouseDownEvent()) { if (age > .4f && position != null && !position.containsEvent(event)) { reason = "click outside"; closeRequested = true; } event.consume(); }
                else if (event.isMouseMoveEvent() || event.isMouseScrollEvent()) event.consume();
            }
        }
        public void buttonPressed(Object data) {}
    }
}

package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CustomUIPanelPlugin;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.*;
import java.util.*;

/**
 * The AI core window's content: cores on the left (cargo count, personality totals), and for the chosen core a second column
 * with a blank core at the top, then every personality of that core type with its temperament and favourite ship class.
 * Buttons are LunaLib elements because the refit screen's modal swallows native ones. Transient UI only; every change goes through AiCoreSwap.
 */
final class AiCoreView implements CustomUIPanelPlugin {
    private final CustomPanelAPI background;
    private final FleetMemberAPI member;
    private final Runnable changed, close;
    private CustomPanelAPI content;
    private TooltipMakerAPI header, left, right, footer;
    private String selected, message = "", pending, signature = "";
    private boolean disposed, needsRebuild;
    private float elapsed;

    AiCoreView(CustomPanelAPI background, FleetMemberAPI member, Runnable changed, Runnable close) {
        this.background = background; this.member = member; this.changed = changed; this.close = close;
    }

    void initialise() {
        content = Global.getSettings().createCustom(background.getPosition().getWidth(), background.getPosition().getHeight(), this);
        background.addComponent(content).inTL(0, 0);
        selected = AiCoreSwap.installedCoreId(member);
        if (selected == null) { List<AiCoreSwap.CoreRow> rows = AiCoreSwap.cores(member); if (!rows.isEmpty()) selected = rows.get(0).id; }
        rebuild();
    }

    void dispose() { disposed = true; pending = null; }

    private void queue(String action) { if (!disposed) pending = action; }

    /** " (Destroyer)" for the ship an active personality serves on, or nothing when that ship cannot be found. */
    private static String shipClass(AiPersonality.Person p) {
        try {
            FleetMemberAPI at = p == null ? null : Plugin.member(p.shipId);
            String c = at == null ? "" : HullAffinity.classNames(at);
            return c.isEmpty() ? "" : " (" + c + ")";
        } catch (RuntimeException e) { return ""; }
    }

    private void button(TooltipMakerAPI t, String label, String action, float width, boolean enabled) {
        t.addSpacer(3);
        new RefitClickButton(t, label, action, width, enabled, this::queue);
    }

    private static final java.awt.Color TEAL = new java.awt.Color(70, 140, 150), GOLD = new java.awt.Color(230, 190, 70), GREY = new java.awt.Color(90, 100, 105);

    /**
     * One framed card: the picture on the left, then the name and stats, then the action button, all inside one outline,
     * so each picture is clearly tied to its own stats and button. The card grows to hold wrapped text.
     */
    private void card(TooltipMakerAPI column, String image, int size, float width, java.awt.Color edge, String title, List<String> lines,
                      String label, String action, boolean enabled) {
        float textX = size + 18, inner = width - textX - 10;
        float need = 8 + 22 + 6 + 30;
        for (String line : lines) need += CrewBoard.wrapped(line, inner) + 2;
        float height = Math.max(size + 16, need);
        CustomPanelAPI card = Global.getSettings().createCustom(width, height, new CrewBoard.CardFrame(edge));
        if (image != null) {
            try {
                TooltipMakerAPI pic = card.createUIElement(size, size, false);
                pic.addImage(image, size, size, 0);
                card.addUIElement(pic).inTL(8, 8);
            } catch (RuntimeException unloadable) { /* picture missing: text only */ }
        }
        TooltipMakerAPI body = card.createUIElement(inner + 4, height - 10, false);
        body.setParaFontVictor14();
        LabelAPI name = OfficerRow.text(body, title, 0);
        if (name != null) { name.setHighlight(title); name.setHighlightColors(com.fs.starfarer.api.util.Misc.getBasePlayerColor()); }
        for (String line : lines) OfficerRow.text(body, line, 2);
        button(body, label, action, Math.min(220f, inner - 6), enabled);
        card.addUIElement(body).inTL(textX, 5);
        column.addCustom(card, 8);
    }

    private String signature() {
        StringBuilder s = new StringBuilder(String.valueOf(AiCoreSwap.installedCoreId(member)));
        AiPersonality.Person on = AiPersonality.on(member);
        s.append(':').append(on == null ? "" : on.id).append(':').append(selected);
        for (AiCoreSwap.CoreRow r : AiCoreSwap.cores(member)) s.append(':').append(r.id).append(r.cargo).append('/').append(r.people).append('/').append(r.free);
        return s.toString();
    }

    private void rebuild() {
        if (disposed) return;
        for (TooltipMakerAPI t : new TooltipMakerAPI[]{header, left, right, footer}) if (t != null) content.removeComponent(t);
        float width = content.getPosition().getWidth(), height = content.getPosition().getHeight();
        float leftW = Math.round(width * .38f) - 18, rightW = width - leftW - 48, bodyH = height - 150;
        String installed = AiCoreSwap.installedCoreId(member);
        AiPersonality.Person on = AiPersonality.on(member);

        header = content.createUIElement(width - 24, 96, false);
        header.addSectionHeading("AI core - " + member.getShipName(), Alignment.MID, 0);
        header.setParaFontVictor14();
        header.addPara(installed == null ? "No AI core is installed." : "Installed: " + AiSub.coreName(installed) + (on == null ? " (no personality)" : " - " + on.name), 5);
        header.addPara("Choose a core, then a personality or a blank core. A different core type is swapped in from cargo; the old one goes back to cargo.", 3);
        if (!message.isEmpty()) header.addPara(message, 3);
        content.addUIElement(header).inTL(12, 4);

        left = content.createUIElement(leftW, bodyH, true);
        left.addSectionHeading("Cores", Alignment.MID, 0);
        float leftCard = leftW - 22, rightCard = rightW - 22;
        List<AiCoreSwap.CoreRow> cores = AiCoreSwap.cores(member);
        if (cores.isEmpty()) left.addPara("No AI cores in cargo.", 6);
        for (AiCoreSwap.CoreRow r : cores) {
            boolean chosen = r.id.equals(selected);
            card(left, CrewBoard.coreIcon(r.id), 56, leftCard, chosen ? GOLD : TEAL, r.name + (r.installed ? "  (installed)" : ""),
                    Arrays.asList("In cargo: " + r.cargo, "Personalities: " + r.people + " (" + r.free + " free)"),
                    chosen ? "Selected" : "Select", "select:" + r.id, !chosen);
        }
        content.addUIElement(left).inTL(12, 104);

        right = content.createUIElement(rightW, bodyH, true);
        if (selected == null) {
            right.addSectionHeading("Personalities", Alignment.MID, 0);
            right.addPara("Select a core to see its personalities.", 6);
        } else {
            right.addSectionHeading(AiSub.coreName(selected) + " - personalities", Alignment.MID, 0);
            boolean blankHere = selected.equals(installed) && on == null;
            card(right, CrewBoard.coreIcon(selected), 72, rightCard, blankHere ? GOLD : TEAL, "Blank core",
                    Arrays.asList("No personality.", "One can develop after " + AiPersonality.developDays() + " days of service."),
                    blankHere ? "Installed" : selected.equals(installed) ? "Remove personality" : "Install blank core", "install:" + selected + ":-", !blankHere);
            for (AiCoreSwap.PersonRow r : AiCoreSwap.personalities(selected, member)) {
                List<String> lines = new ArrayList<String>();
                lines.add(capital(r.temperament) + (r.attuned ? "  |  attuned" : ""));
                lines.add(r.favourite == null ? "No favourite ship class." : "Favourite ship class: " + r.favourite);
                String quirks = AiChatter.traitNames(AiPersonality.traitsOf(r.person));
                if (!quirks.isEmpty()) lines.add(quirks);
                String label; boolean enabled;
                if ("here".equals(r.state)) { label = "In command"; enabled = false; String c = HullAffinity.classNames(member); lines.add("Serving on this ship" + (c.isEmpty() ? "" : " (" + c + ")")); }
                else if ("elsewhere".equals(r.state)) { label = "On " + (r.shipName == null ? "another ship" : r.shipName);
                    lines.add("Serving on " + (r.shipName == null ? "another ship" : r.shipName) + shipClass(r.person)); enabled = false; }
                else { label = selected.equals(installed) ? "Take command" : AiCores.count(selected) > 0 ? "Install with this personality" : "No core in cargo"; enabled = selected.equals(installed) || AiCores.count(selected) > 0; }
                card(right, r.person.portrait, 72, rightCard, "here".equals(r.state) ? GOLD : "elsewhere".equals(r.state) ? GREY : TEAL,
                        r.person.name, lines, label, "install:" + selected + ":" + r.person.id, enabled);
            }
        }
        content.addUIElement(right).inTL(leftW + 36, 104);

        footer = content.createUIElement(width - 24, 32, false);
        if (installed != null) button(footer, "Remove core", "remove", 160, true);
        button(footer, "Close", "close", 120, true);
        content.addUIElement(footer).inTL(12, height - 36);
        signature = signature();
        needsRebuild = false;
    }

    static String capital(String s) { return s == null || s.isEmpty() ? "" : Character.toUpperCase(s.charAt(0)) + s.substring(1); }

    private void act(String action) {
        if (action.equals("close")) { close.run(); return; }
        if (action.startsWith("select:")) { selected = action.substring(7); needsRebuild = true; return; }
        String error;
        if (action.equals("remove")) error = AiCoreSwap.remove(member);
        else if (action.startsWith("install:")) {
            int split = action.lastIndexOf(':');
            String core = action.substring(8, split), person = action.substring(split + 1);
            error = AiCoreSwap.apply(member, core, person.equals("-") ? null : person);
            if (error == null) selected = core;
        } else return;
        message = error == null ? "Done." : error;
        Global.getLogger(AiCoreView.class).info("AI core window on " + member.getShipName() + ": " + action + " -> " + (error == null ? "ok" : error));
        if (error == null && changed != null) changed.run();
        needsRebuild = true;
    }

    public void advance(float amount) {
        try {
            if (disposed || content == null) return;
            if (pending != null) { String action = pending; pending = null; act(action); }
            elapsed += amount;
            if (elapsed > .25f) { elapsed = 0; if (Plugin.member(member.getId()) == null) { close.run(); return; } if (!signature.equals(signature())) needsRebuild = true; }
            if (needsRebuild) rebuild();
        } catch (Throwable failure) { Safe.fail("AiCoreView.advance", failure); }
    }

    public void positionChanged(PositionAPI p) {}
    public void renderBelow(float a) {}
    public void render(float a) {}
    public void processInput(List<InputEventAPI> events) {}
    public void buttonPressed(Object id) {}
}

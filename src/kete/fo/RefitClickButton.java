package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import lunalib.lunaUI.elements.LunaElement;
import java.awt.Color;
import java.util.Collections;
import java.util.function.Consumer;

/** LunaLib's refit modal intercepts native buttons; use its own input elements. */
@SuppressWarnings("this-escape")
public class RefitClickButton extends LunaElement {
    public final String label, action;
    public final boolean enabled;
    private final Consumer<String> handler;
    public RefitClickButton(TooltipMakerAPI tooltip, String label, String action, float width, boolean enabled, Consumer<String> handler) {
        super(tooltip, width, 28);
        this.label=label;this.action=action;this.enabled=enabled;this.handler=handler;
        setEnableTransparency(true);setBackgroundAlpha(enabled?.8f:.3f);setBorderAlpha(enabled?1:.4f);
        addText(label,enabled?Misc.getBasePlayerColor():Color.GRAY,Misc.getHighlightColor(),Collections.<String>emptyList());
        centerText();
    }
    /** Bonus text is literal. LunaLib's helper uses the formatted addPara overload. */
    public void addLiteralTooltip(final String text,final float width,TooltipMakerAPI.TooltipLocation location){
        getParentElement().addTooltipToPrevious(new TooltipMakerAPI.TooltipCreator(){
            public boolean isTooltipExpandable(Object data){return false;}
            public float getTooltipWidth(Object data){return width;}
            public void createTooltip(TooltipMakerAPI tooltip,boolean expanded,Object data){OfficerRow.text(tooltip,text,0);}
        },location);
    }
    @Override public void onClick(InputEventAPI event) {
        if (!enabled || !event.isLMBEvent()) return;
        if (Global.getSoundPlayer()!=null) playClickSound();
        handler.accept(action);
    }
}

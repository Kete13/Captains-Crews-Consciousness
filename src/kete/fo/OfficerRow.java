package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.ui.*;
import java.util.function.Consumer;
import java.awt.Color;
import java.util.*;
import java.util.regex.*;

/** Fixed-height portrait/details rows shared by assignment and recruitment. */
public final class OfficerRow {
    public static final float HEIGHT=212, STEP=216;
    private OfficerRow(){}
    public static final Color BONUS=new Color(255,220,90),ACTIVE=new Color(100,235,125),INACTIVE=new Color(245,105,105);
    // Use the literal overload, then highlight: percent signs never enter String.format.
    public static LabelAPI text(TooltipMakerAPI tooltip,String value,float pad){
        LabelAPI label=tooltip.addPara(value,pad);if(label==null)return null;
        Matcher matcher=Pattern.compile("(?i)\\b(?:inactive|active|duties suspended)\\b|[+-]\\d+(?:\\.\\d+)?(?:%| pp)?(?:/[0-9]+)*").matcher(value);
        List<String> highlights=new ArrayList<String>();List<Color> colors=new ArrayList<Color>();
        while(matcher.find()){String token=matcher.group();highlights.add(token);colors.add(token.equalsIgnoreCase("active")?ACTIVE:token.equalsIgnoreCase("inactive")||token.equalsIgnoreCase("duties suspended")?INACTIVE:BONUS);}
        if(!highlights.isEmpty()){label.setHighlight(highlights.toArray(new String[0]));label.setHighlightColors(colors.toArray(new Color[0]));}return label;
    }
    public static LabelAPI bonus(TooltipMakerAPI tooltip,String prefix,String value,float pad){LabelAPI label=tooltip.addPara(prefix+value,pad);if(label!=null){label.setHighlight(value);label.setHighlightColor(BONUS);}return label;}
    public static void traits(TooltipMakerAPI tooltip,final Plugin.Officer officer,float pad,boolean compact){String waiting=CaptainCrew.reserveStatus(officer);if(!waiting.isEmpty())text(tooltip,waiting,pad);text(tooltip,compact?Familiarity.shortDescription(officer,Familiarity.member(officer)):Familiarity.description(officer,Familiarity.member(officer)),pad);int named=NamedCrew.index(officer);if(named>=0)text(tooltip,"Signature: "+NamedCrew.SKILL[named]+(compact?"":" — "+NamedCrew.EFFECT[named]),pad);String dossier=DossierCrew.id(officer);if(dossier!=null)text(tooltip,"Signature: "+DossierCrew.def(dossier).signature+(compact?"":" — "+DossierCrew.def(dossier).effect),pad);text(tooltip,"Traits: "+(compact?Trait.names(officer):Trait.describe(officer)),pad);if(compact&&!Trait.list(officer).isEmpty())tooltip.addTooltipToPrevious(new TooltipMakerAPI.TooltipCreator(){public boolean isTooltipExpandable(Object data){return false;}public float getTooltipWidth(Object data){return 360;}public void createTooltip(TooltipMakerAPI t,boolean expanded,Object data){OfficerRow.text(t,Trait.describe(officer),0);}},TooltipMakerAPI.TooltipLocation.RIGHT);}
    public static String duty(Plugin.Officer officer){com.fs.starfarer.api.fleet.FleetMemberAPI member=Familiarity.member(officer);if(member!=null&&officer.role.phaseRole()&&!member.getHullSpec().isPhase())return "Inactive: requires a phase ship";return member!=null&&Plugin.active(member).contains(officer)?"Active":"Inactive";}

    public static String shortBonus(Role role){switch(role){
        case HELM:return "+3% speed; +5% manoeuvrability";case GUNNERY:return "+3% weapon damage";
        case ENGINEERING:return "+3% flux dissipation";case TACTICAL:return "+10% point-defence range";
        case DAMAGE_CONTROL:return "+3% armour";case SCIENCE:return "Survey machinery -5/10/15/20";
        case SALVAGE:return "+5 pp salvage contribution";case QUARTERMASTER:return "-5% supply maintenance";
        case FLIGHT:return "+5% fighter/bomber damage";case SIGNALS:return "-5% sensor profile";
        case PURSUIT:return "+5% pursuit speed";case GROUND:return "+10 raid ground support";
        case FLIGHT_DECK:return "-5% fighter replacement time";case JUMP:return "-5% fuel consumption";
        case SURGEON:return "-10% ship/fighter crew losses";case STEWARD:return "+5% CR recovery rate";case EPIDEMIOLOGIST:return "-10% non-combat crew losses (fleet)";case COMBAT_MEDIC:return "-10% raid marine casualties (fleet)";case FLIGHT_SURGEON:return "-20% fighter crew losses (this carrier)";
        case BALLISTICS:return "+5% projectile velocity";case MISSILES:return "+5% missile ammo";case FIRE_CONTROL:return "+5 pp autofire accuracy";
        case CHIEF_ENGINEER:return "-10% malfunction chance";case SHIELDS:return "-3% shield damage taken";case REPAIRS:return "-5% component repair time";
        case EXECUTIVE:return "+5% peak-performance time";case EW:return "+1 pp ECM contribution";case SENSORS:return "+5% sensor strength";case CARGO:return "+5% cargo capacity";case HANGAR:return "+5% fighter hull";
        default:return role.bonus;
    }}
    public static void describe(TooltipMakerAPI parent,Plugin.Officer officer,float portraitSize){describe(parent,officer,portraitSize,Math.max(300,parent.getPosition().getWidth()-12));}
    public static void describe(TooltipMakerAPI parent,Plugin.Officer officer,float portraitSize,float width){
        CustomPanelAPI card=Global.getSettings().createCustom(width,220,null);card.addComponent(DepartmentPortrait.create(officer,portraitSize)).inTL(0,0);
        TooltipMakerAPI text=card.createUIElement(width-portraitSize-16,0,false);text.setParaFontVictor14();OfficerRow.text(text,officer.person.getNameString(),0);OfficerRow.text(text,officer.role.title+" | "+Progression.rank(officer),1);OfficerRow.text(text,Department.of(officer.role).title,1);OfficerRow.bonus(text,"Ship: ",Progression.bonus(officer),2);OfficerRow.bonus(text,"Fleet: ",FleetSupport.bonus(officer),3);OfficerRow.text(text,Affinity.description(officer),3);OfficerRow.traits(text,officer,3,false);card.addUIElement(text).inTL(portraitSize+12,0);card.getPosition().setSize(width,Math.max(portraitSize+4,text.getHeightSoFar()+4));parent.addCustom(card,5);
    }
    public static void add(TooltipMakerAPI parent,Plugin.Officer officer,float width,String status,String label,String action,String reason,Consumer<String> handler){
        CustomPanelAPI row=Global.getSettings().createCustom(width,HEIGHT,null);
        row.addComponent(DepartmentPortrait.create(officer,48)).inTL(0,8);
        TooltipMakerAPI details=row.createUIElement(Math.max(140,width-148),HEIGHT,false);details.setParaFontVictor14();
        OfficerRow.text(details,officer.person.getNameString(),0);OfficerRow.text(details,officer.role.title,1);OfficerRow.bonus(details,"Ship: ",Progression.shortBonus(officer),1);
        OfficerRow.text(details,Progression.rank(officer)+" | "+trim(status,30),1);
        row.addUIElement(details).inTL(56,0);
        TooltipMakerAPI background=row.createUIElement(Math.max(140,width-56),0,false);background.setParaFontVictor14();
        if(!Affinity.backgroundLine(officer).isEmpty())OfficerRow.text(background,Affinity.backgroundLine(officer),0);
        if(!Affinity.trainingLine(officer).isEmpty())OfficerRow.text(background,Affinity.trainingLine(officer),1);
        if(!Affinity.conditionLine(officer).isEmpty())OfficerRow.text(background,Affinity.conditionLine(officer),1);
        OfficerRow.bonus(background,"Fleet: ",FleetSupport.shortBonus(officer),1);OfficerRow.traits(background,officer,3,true);
        row.addUIElement(background).inTL(56,74);
        TooltipMakerAPI controls=row.createUIElement(80,28,false);RefitClickButton button=new RefitClickButton(controls,label,action,80,reason==null,handler);
        String dossierTooltip=DossierCrew.id(officer);
        button.addLiteralTooltip((dossierTooltip==null?"":"Signature: "+DossierCrew.def(dossierTooltip).signature+". "+DossierCrew.def(dossierTooltip).effect+"\n")+(reason==null?Progression.bonus(officer):reason)+"\n"+Affinity.description(officer)+"\n"+FleetSupport.description(officer)+"\n"+Trait.describe(officer)+"\n"+Familiarity.description(officer,Familiarity.member(officer))+(NamedCrew.index(officer)>=0?"\nSignature: "+NamedCrew.SKILL[NamedCrew.index(officer)]+". "+NamedCrew.EFFECT[NamedCrew.index(officer)]:""),360,TooltipMakerAPI.TooltipLocation.LEFT);
        row.addUIElement(controls).inTL(width-80,20);parent.addCustom(row,4);
    }
    private static String trim(String value,int max){return value==null?"":value.length()>max?value.substring(0,max-3)+"...":value;}
}

package kete.fo;
import java.awt.Color;
/** Department is a visual grouping; role remains the fixed mechanical specialisation. */
public enum Department {
 COMMAND("Command and Tactics",new Color(214,79,76)),ENGINEERING("Engineering",new Color(224,184,75)),SCIENCE("Science and Intelligence",new Color(77,160,230)),NAVIGATION("Navigation",new Color(81,194,112)),OPERATIONS("Operations and Logistics",new Color(176,119,222)),PERSONNEL("Medical and Personnel",new Color(201,211,222));
 public final String title;public final Color color;Department(String title,Color color){this.title=title;this.color=color;}
 public static Department of(Role role){switch(role){case PROPULSION_ENGINEER:case HELM:case JUMP:case PURSUIT:return NAVIGATION;case SHIELD_TECHNICIAN:case DAMAGE_CONTROL_CHIEF:case REACTOR_SPECIALIST:case PHASE_SYSTEMS:case ENGINEERING:case DAMAGE_CONTROL:case CHIEF_ENGINEER:case SHIELDS:case REPAIRS:case HANGAR:return ENGINEERING;case SCIENCE:case SIGNALS:case FIRE_CONTROL:case EW:case SENSORS:return SCIENCE;case SALVAGE:case QUARTERMASTER:case CARGO:case FLIGHT_DECK:return OPERATIONS;case SURGEON:case STEWARD:case EPIDEMIOLOGIST:case COMBAT_MEDIC:case FLIGHT_SURGEON:return PERSONNEL;default:return COMMAND;}}
}

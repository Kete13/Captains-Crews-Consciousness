package legendaryhulls;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.characters.*;
import com.fs.starfarer.api.characters.FullName.Gender;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
public class LegendaryCaptains {
 private static final String[] FIRST={"Irena","Sable","Mateo","Hana","Lin","Lucien","Nyx","Esme","Darius","Sevrin","Amara","Basilio","Cassian","Elian","Seraphine","Mara","Elias","Nadiya","Juno","Elias","Petra","Mei","Silas","Orin", "Ivo", "Zora", "Balthazar", "Tamsin", "Ysabet","Octavian","Ilya","Dax","Roland","Branka","Gideon","Rhea","Tomas","Jett","Mavis","Selene","Unit","Corvin","Vesper","Silas","Mira","Tamsin"};
 private static final String[] LAST={"Voss","Okonkwo","Rook","Imani","Qadir","Valcourt","Serrano","Kade","Holt","Vale","Sayegh","Quill","Thorne","Vey","Marr","Venn","Corven","Sol","Rask","Finch","Korr","Arakawa","Wren","Black", "Reznik", "Flint", "Pike", "Dacre", "","Rehn","Chen","Mercer","Harker","Drazic","Shaw","Vance","Greaves","Halden","Tolland","Arct","ECHO-7","Rook","Kade","Venn","Quill","Grey"};
 private static final String[] PORTRAIT={"01_irena_voss","02_sable_okonkwo","03_mateo_rook","04_hana_imani","05_lin_qadir","06_lucien_valcourt","07_nyx_serrano","08_esme_kade","09_darius_holt","10_sevrin_vale","11_amara_sayegh","12_basilio_quill","13_admiral_cassian_thorne","14_dr_elian_vey","15_seraphine_marr","16_mara_venn","17_elias_corven","18_nadiya_sol","19_juno_rask","20_elias_finch","21_petra_korr","22_mei_arakawa","23_silas_wren","24_orin_black", "25_ivo_reznik", "26_zora_flint", "27_balthazar_pike", "28_tamsin_dacre", "29_ysabet","30_black_ledger","31_redacted","32_final_notice","33_iron_oath","34_last_bastion","35_broken_spear","36_ghostrunner","37_false_manifest","38_needles_eye","39_dead_drop","40_first_voice","41_second_voice","42_gallows","43_carrion","44_raven","45_jackdaw","46_magpie"};
 public static String portrait(int i){return "graphics/portraits/legendaryhulls/"+PORTRAIT[i]+".png";}
 /** Loads every legend portrait texture. Safe to call repeatedly; a missing file is logged, never fatal. */
 public static void preloadPortraits(){
  for(int i=0;i<PORTRAIT.length;i++)try{Global.getSettings().loadTexture(portrait(i));}catch(Throwable t){Global.getLogger(LegendaryCaptains.class).warn("Could not preload notable portrait: "+portrait(i),t);}
 }
 public static void loadPortrait(int i){try{Global.getSettings().loadTexture(portrait(i));}catch(java.io.IOException ex){throw new RuntimeException("Could not load notable portrait: "+portrait(i),ex);}}
 private static void identity(PersonAPI p,int i){
  loadPortrait(i);
  Gender g=(i==0||i==1||i==3||i==6||i==7||i==10||i==14||i==15||i==17||i==18||i==20||i==21||i==25||i==27||i==28||i==30||i==33||i==35||i==38||i==39||i==40||i==42||i==44||i==45)?Gender.FEMALE:Gender.MALE;
  p.setName(new FullName(FIRST[i],LAST[i],g));p.setPortraitSprite(portrait(i));
 }
 public static PersonAPI create(int i){PersonAPI p=Global.getFactory().createPerson();p.setFaction("independent");identity(p,i);CaptainRoster.initialize(p,i);return p;}
 public static void setMissionCommander(com.fs.starfarer.api.mission.MissionDefinitionAPI api,int i){if(i<0||i>=CaptainRoster.NAMES.length)return;PersonAPI p=api.getDefaultCommander(com.fs.starfarer.api.mission.FleetSide.PLAYER);if(p!=null){identity(p,i);CaptainRoster.initialize(p,i);}}
 public static void assignForMission(FleetMemberAPI m,int i){if(m==null||i<0||i>=CaptainRoster.NAMES.length)return;m.setCaptain(create(i));CaptainTransfer.update(m);}
 public static void assign(FleetMemberAPI m,int i){
  if(m==null||i<0||i>=CaptainRoster.NAMES.length||(m.getCaptain()!=null&&m.getCaptain().isPlayer()))return;
  if(LegendRecruitment.recruited(i)){if(CaptainRoster.index(m.getCaptain())==i)m.setCaptain(null);CaptainTransfer.update(m);return;}
  m.setCaptain(LegendRecruitment.person(i));CaptainTransfer.update(m);
 }
}

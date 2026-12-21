package legendaryhulls;

public class BarRollLogTests {
    static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
    public static void main(String[] args){
        BarRollLog log=new BarRollLog();
        String a=log.record("Jangala",100,0.4f,0.125f,50,false,"");
        check(a!=null&&a.contains("no offer")&&a.contains("1 rolls, 0 offers"),"first roll counted: "+a);
        check(log.record("Jangala",100,0.4f,0.125f,50,false,"")==null,"same market and month counted once");
        String b=log.record("Jangala",101,0.05f,0.125f,50,true,"Irena Voss");
        check(b!=null&&b.contains("OFFER Irena Voss")&&b.contains("2 rolls, 1 offers (50.0%; expected 12.5%)"),"offer counted: "+b);
        String c=log.record("Chalcedon",101,0f,0.125f,0,false,"");
        check(c!=null&&c.contains("no captain available")&&log.rolls()==2&&log.offers()==1,"empty pool not counted as a roll: "+c);
        System.out.println("BarRollLogTests passed");
    }
}

package partyhud;
import java.util.*;
public class Check {
 static void ok(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  ok(Rules.settings(37)==37);
  System.setProperty("partyhudlocal.v1.mask","0");ok(Rules.settings(37)==0);
  System.setProperty("partyhudlocal.v1.mask","2048");ok(Rules.settings(37)==37);
  System.clearProperty("partyhudlocal.v1.mask");
  ok(Rules.cue(4,"§cALTO").equals("§cALTO"));
  ok(Rules.cue(6,"Esperando orden de Zeus").isEmpty());
  ok(Rules.cue(7,"Centrado sobre el agua").length()>0);
  for(int i=0;i<10;i++)ok(Rules.game(Arrays.asList("Juego:","","§a"+Rules.NAMES[i]))==i);
  ok(Rules.game(Arrays.asList("Juego: Pozo de Agua","Tiempo: 00:00"))==-1);
  ok(Rules.game(Arrays.asList("Juego: Spleef","Juego: Parkour"))==-1);
  ok(Rules.pool((x,y,z)->0,.5,20,.5,8,48)==null);
  ok(Rules.pool((x,y,z)->y==7?2:y==6?1:0,.5,20,.5,8,48)==null);
  int[] hit=Rules.pool((x,y,z)->y==5?(x==2&&z==0?1:2):0,.5,20,.5,8,48);
  ok(Arrays.equals(hit,new int[]{2,5,0}));
  ok(Rules.pool((x,y,z)->y==12?2:y==5?1:0,.5,20,.5,8,48)==null);
  System.out.println("PASS 10 games, transition, ambiguity, dry, covered, isolated water, overhead obstacle");
 }
}

import com.destroy.module.impl.PartyGamesModule;
import com.destroy.module.setting.*;
import java.util.*;
public class PartyMenuCheck {
 public static void main(String[] args){
  List<Setting> settings=new PartyGamesModule().getSettings();
  String[] labels={"Fiesta de Bloques ESP","Suelo Colorido","Paintball","Spleef","PizzaSpleef","Parkour","Semáforo","Zona Rápida","Zeus Dice","Pozo de Agua","Cortacésped","Cazador de Granja"};
  Set<String> distinct=new HashSet<>();
  for(Setting s:settings)if(!distinct.add(s.getName()))throw new AssertionError(s.getName());
  for(int i=0;i<labels.length;i++){
   Setting s=settings.get(i);
   if(!(s instanceof BooleanSetting)||!s.isVisible()||!s.getName().equals((i<2?"":"HUD · ")+labels[i]))throw new AssertionError(s.getName());
  }
  System.out.println("PASS: 12 visible switches in order, unique settings");
 }
}

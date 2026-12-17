package com.destroy.module.impl.partygames;
public class VisualCheck {
 static void check(boolean pass){if(!pass) throw new AssertionError();}
 public static void main(String[] args){
   String[] names={"Paintball","Spleef","Pizza Spleef","Parkour","Semaforo","Zona Rapida","Zeus Dice","Pozo de Agua","Cortacesped","Cazador de Granja"};
   for(int i=0;i<10;i++)check(RoundVisuals.identify("§a"+names[i])==i);
   check(RoundVisuals.NAMES.length==28);
   java.util.Set<Integer> ids=new java.util.HashSet<>();
   for(String name:RoundVisuals.NAMES){
       int id=RoundVisuals.identify("§b"+name);
       check(id>=0&&ids.add(id)&&RoundVisuals.NAMES[id].equals(name));
   }
   check(RoundVisuals.identify("No reconocido")==-1);
   check(ExtraVisuals.match(35,3,(35<<4)|3).equals("Coincide"));
   check(ExtraVisuals.match(35,3,(35<<4)|2).equals("No coincide"));
   check(ExtraVisuals.match(35,3,(159<<4)|3).equals("No coincide"));
   check(ExtraVisuals.tool("log").equals("Hacha"));
   check(ExtraVisuals.tool("dirt").equals("Pala"));
   check(ExtraVisuals.tool("stone").equals("Pico"));
   check(RoundVisuals.identify(null)==-1);
   check(RoundVisuals.find(7,.5,20,.5,0,(x,y,z)->0)==null);
   check(RoundVisuals.find(7,.5,20,.5,0,(x,y,z)->y==4?35:y==3?9:0)==null);
   int[] hit=RoundVisuals.find(7,.5,20,.5,0,(x,y,z)->y==5?(x==2&&z==0?9:35):0);
   check(hit!=null&&hit[0]==2&&hit[1]==5&&hit[2]==0);
   check(RoundVisuals.find(8,.5,20,.5,0,(x,y,z)->y==20?31:0)!=null);
   check(RoundVisuals.find(5,.5,20,.5,0,(x,y,z)->y==19?79:0)!=null);
   check(RoundVisuals.find(3,.5,20,.5,0,(x,y,z)->y==19&&z<0?1:0)==null);
   System.out.println("PASS: 28 unique modes, exclusions, colors and tools, 3 pool cases, grass, ice and parkour");
 }
}

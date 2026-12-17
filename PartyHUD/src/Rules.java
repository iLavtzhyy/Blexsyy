package partyhud;
import java.text.Normalizer;
import java.util.*;
final class Rules {
    static int settings(int local){
        int shared=Integer.getInteger("partyhudlocal.v1.mask",-1);
        return shared>=0 && shared<=2047?shared:local;
    }
    static String cue(int game,String hint){
        if(game==4 && hint.startsWith("§"))return hint;
        if(game==6 && !hint.startsWith("Esperando"))return hint;
        if(game==7 && (hint.startsWith("Centrado")||hint.startsWith("En el agua")||hint.startsWith("Hueco")||hint.startsWith("Sin agua")))return hint;
        if(game==0 && hint.startsWith("Jugador"))return "objetivo";
        if((game==1||game==2)&&hint.startsWith("Cuidado"))return "apoyo";
        if((game==3||game==5||game==8)&&hint.contains(" · "))return "cerca";
        if(game==9 && !hint.startsWith("Apunta"))return "animal";
        return "";
    }
    static final String[] NAMES={"Paintball","Spleef","PizzaSpleef","Parkour","Semáforo","Zona Rápida","Zeus Dice","Pozo de Agua","Cortacésped","Cazador de Granja"};
    static String norm(String s){return Normalizer.normalize(s.replaceAll("§.",""),Normalizer.Form.NFD).replaceAll("\\p{M}","").trim().toLowerCase(Locale.ROOT).replaceAll("\\s+"," ");}
    static int game(List<String> lines){
        int found=-1; boolean label=false;
        for(int i=0;i<lines.size();i++){
            String s=norm(lines.get(i));
            if(s.contains("iniciando")||s.contains("siguiente minijuego")||s.matches("tiempo *: *0+:00")||s.contains("fin de ronda"))return -1;
            if(!s.matches("juego *:.*"))continue;
            if(label)return -1;
            label=true;
            String name=s.substring(s.indexOf(':')+1).trim();
            for(int j=i+1;name.isEmpty()&&j<lines.size();j++)name=norm(lines.get(j));
            for(int k=0;k<NAMES.length;k++)if(norm(NAMES[k]).replace(" ","").equals(name.replace(" ","")))found=k;
        }
        return found;
    }
    interface Grid { int cell(int x,int y,int z); } // 0 air, 1 water, 2 solid or unknown
    static int[] pool(Grid grid,double px,double py,double pz,int radius,int depth){
        int cx=(int)Math.floor(px),cz=(int)Math.floor(pz),top=(int)Math.floor(py);
        int[] best=null; double score=Double.MAX_VALUE;
        for(int dx=-radius;dx<=radius;dx++)for(int dz=-radius;dz<=radius;dz++){
            if(dx*dx+dz*dz>radius*radius)continue;
            int x=cx+dx,z=cz+dz;
            for(int y=top+1;y>=Math.max(0,top-depth);y--){
                int tile=grid.cell(x,y,z);
                if(tile==0)continue;
                if(tile==1 && y<=top-1 && grid.cell(x,y+1,z)==0 && grid.cell(x,y+2,z)==0){
                    double d=(x+.5-px)*(x+.5-px)+(z+.5-pz)*(z+.5-pz);
                    if(d<score){score=d;best=new int[]{x,y,z};}
                }
                break;
            }
        }
        return best;
    }
    static String direction(double dx,double dz,float yaw){
        double delta=Math.toDegrees(Math.atan2(-dx,dz))-yaw;
        return new String[]{"Frente","Derecha 45°","Derecha","Derecha 135°","Atrás","Izquierda 135°","Izquierda","Izquierda 45°"}[Math.floorMod((int)Math.round(delta/45),8)];
    }
}

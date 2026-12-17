package com.destroy.module.impl.partygames;

import com.destroy.gui.SoftHud;
import com.destroy.util.ScreenScale;
import com.destroy.wrapper.MinecraftWrapper;
import java.util.Locale;

/** Read-only round information. No keyboard, movement or interaction calls. */
public final class RoundVisuals {
    // Stable catalog positions shared by the PartyGames settings and the visual labels.
    public static final int PAINTBALL = 0;
    public static final int SPLEEF = 1;
    public static final int PIZZA_SPLEEF = 2;
    public static final int PARKOUR = 3;
    public static final int SEMAFORO = 4;
    public static final int ZONA_RAPIDA = 5;
    public static final int ZEUS_DICE = 6;
    public static final int POZO_DE_AGUA = 7;
    public static final int CORTACESPED = 8;
    public static final int CAZADOR_DE_GRANJA = 9;
    private static final String[] BASE = {
        "Paintball", "Spleef", "PizzaSpleef", "Parkour", "Semáforo",
        "Zona Rápida", "Zeus Dice", "Pozo de Agua", "Cortacésped", "Cazador de Granja"
    };
    public static final String[] NAMES;
    public static int primaryCount(){return BASE.length;}
    private final ExtraVisuals extra=new ExtraVisuals();
    private static final ExtraVisuals.Mode[] MODES=ExtraVisuals.Mode.values();
    static {
        NAMES=java.util.Arrays.copyOf(BASE,BASE.length+MODES.length);
        for(int i=0;i<MODES.length;i++)NAMES[BASE.length+i]=MODES[i].title;
    }
    private volatile String[] rows;
    private volatile long expires;
    private volatile String order="";
    private volatile long orderUntil;
    private int mode=-1;
    public static int identify(String name){
        String key=PgScoreboard.normalize(PgScoreboard.strip(name)).replaceAll("\\s+","");
        for(int i=0;i<NAMES.length;i++)if(PgScoreboard.normalize(NAMES[i]).replace(" ","").equals(key))return i;
        ExtraVisuals.Mode found=ExtraVisuals.identify(name); return found==null?-1:BASE.length+found.ordinal();
    }
    public void clear(){extra.clear();rows=null;order="";orderUntil=0;mode=-1;}
    public void chat(String msg){
        String plain=PgScoreboard.strip(msg).trim();
        if(!plain.matches("(?i)^zeus dice *[»>].*"))return;
        String body=plain.replaceFirst("^[^»>]*[»>]","").trim();
        String n=PgScoreboard.normalize(body);
        order=n.contains("siguiente minijuego")||n.contains("terminad")?"":body;
        orderUntil=System.currentTimeMillis()+5000;
    }
    public void update(int index,Object player){
        if(mode!=index){clear();mode=index;}
        if(index<0||index>=NAMES.length){clear();return;}
        if(index>=BASE.length){extra.update(MODES[index-BASE.length],player);return;}
        rows=new String[]{NAMES[index],hint(index,player)};
        expires=System.currentTimeMillis()+600;
    }
    private String hint(int i,Object p){
        PgPlayer.Stack[] bar=PgPlayer.hotbar();
        int slot=MinecraftWrapper.getHotbarSlot();
        PgPlayer.Stack item=slot>=0&&slot<bar.length?bar[slot]:null;
        String tool=item==null||item.name==null?"":item.name;
        if(i==0)return !tool.endsWith("_hoe")?"Selecciona la azada":MinecraftWrapper.isPlayerEntity(MinecraftWrapper.getPointedEntity())?"Jugador en la mira":"Azada lista";
        if(i==1||i==2){
            if(i==1&&!tool.endsWith("_shovel"))return "Selecciona la pala";
            if(i==2&&!tool.endsWith("_pickaxe"))return "Selecciona el pico";
            int[] b=MinecraftWrapper.getPointedBlockPos();
            if(b==null)return "Apunta a un bloque";
            if(b[0]==floor(PgPlayer.x(p))&&b[1]==floor(PgPlayer.y(p)-.05)&&b[2]==floor(PgPlayer.z(p)))return "Cuidado con tu apoyo";
            return PgBlocks.describe(PgBlocks.state(b[0],b[1],b[2]));
        }
        if(i==4){
            if(tool.equals("wool")||tool.equals("stained_hardened_clay")||tool.equals("stained_glass")){
                switch(item.damage){case 14:return "Rojo / ALTO";case 5:case 13:return "Verde / AVANZA";case 4:return "Amarillo / PREPARA";}
            }
            return "Sin señal de color en mano";
        }
        if(i==6)return System.currentTimeMillis()<orderUntil&&!order.isEmpty()?order:"Esperando orden";
        if(i==9){
            Object entity=MinecraftWrapper.getPointedEntity();
            if(entity==null)return "Apunta a un animal";
            String name=MinecraftWrapper.getPlayerName(entity);
            return "Unknown".equals(name)?"Sin etiqueta de puntos":name;
        }
        return nearby(i,p);
    }
    static int floor(double n){return (int)Math.floor(n);}
    interface Blocks { int id(int x,int y,int z); }
    static int[] find(int mode,double px,double py,double pz,float yaw,Blocks blocks){
        double best=Double.MAX_VALUE,angle=Math.toRadians(yaw);
        int[] result=null;
        int cx=floor(px),cy=floor(py),cz=floor(pz),radius=mode==7?8:6;
        for(int x=cx-radius;x<=cx+radius;x++)for(int z=cz-radius;z<=cz+radius;z++){
            double dx=x+.5-px,dz=z+.5-pz,d=dx*dx+dz*dz;
            if(d>radius*radius||d>=best)continue;
            if(mode==3&&-dx*Math.sin(angle)+dz*Math.cos(angle)<1.2)continue;
            for(int y=Math.min(255,cy+2);y>=Math.max(0,cy-(mode==7?48:2));y--){
                int id=blocks.id(x,y,z);
                if(id==0)continue;
                boolean match=mode==7?id==9&&y<cy:mode==8?id==31:mode==5?id==79||id==174:
                    y<=cy&&id!=8&&id!=9&&id!=10&&id!=11&&id!=31&&id!=51&&id!=65&&id!=106;
                if(match&&id>0){best=d;result=new int[]{x,y,z};}
                break;
            }
        }
        return result;
    }
    private String nearby(int index,Object p){
        double x=PgPlayer.x(p),z=PgPlayer.z(p);
        float yaw=PgPlayer.yaw(p);
        int[] b=find(index,x,PgPlayer.y(p),z,yaw,(a,y,c)->PgBlocks.blockOf(PgBlocks.state(a,y,c)));
        if(b==null)return index==7?"Sin agua libre":"Sin objetivo cercano";
        double dx=b[0]+.5-x,dz=b[2]+.5-z,dist=Math.hypot(dx,dz);
        String label=index==7?"Agua":index==8?"Hierba":index==5?"Hielo":"Posible apoyo";
        if(dist<.25)return label+" debajo";
        double turn=Math.toDegrees(Math.atan2(-dx,dz))-yaw;
        String dir=new String[]{"frente","derecha 45°","derecha","derecha 135°","atrás","izquierda 135°","izquierda","izquierda 45°"}[Math.floorMod((int)Math.round(turn/45),8)];
        return String.format(Locale.ROOT,"%s / %s / %.1f m",label,dir,dist);
    }
    public void render(){
        if(mode>=BASE.length){extra.render();return;}
        String[] r=rows;
        if(r==null||System.currentTimeMillis()>expires||MinecraftWrapper.isGuiOpen())return;
        float scale=1f,pad=SoftHud.padX(scale),h=SoftHud.rowHeight(scale);
        float limit=ScreenScale.width()-32-2*pad;
        if(limit<90)return;
        String line=r[1].replaceAll("[\\r\\n]"," ");
        if(line.length()>120)line=line.substring(0,120);
        int end=line.length();
        while(end>1&&SoftHud.textWidth(line.substring(0,end),scale)>limit-12)end--;
        if(end<line.length())line=line.substring(0,end)+"...";
        float width=Math.max(SoftHud.textWidth(line,scale),SoftHud.textWidth(r[0],scale))+2*pad;
        SoftHud.background(12,54,width,h*2,scale,88,1f);
        SoftHud.segment(12+pad,54,r[0],0xffccadff,scale,1f,true);
        SoftHud.segment(12+pad,54+h,line,0xfff3f1ff,scale,1f,true);
    }
}

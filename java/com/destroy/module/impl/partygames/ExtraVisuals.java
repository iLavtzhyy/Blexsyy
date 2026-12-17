package com.destroy.module.impl.partygames;

import com.destroy.wrapper.MinecraftWrapper;
import com.destroy.gui.SoftHud;
import com.destroy.util.ScreenScale;
import java.util.Locale;

/** Additional read-only HUD cards. No input, packet, or world changes. */
public final class ExtraVisuals {
    public enum Mode {
        ARENA("Todos contra Todos"), OITC("OITC"), QUAKE("QuakeCraft"),
        SNOW("Guerra de Nieve"), TNT("TNT Tag"), FALL("Caída Libre"),
        LAB("Escapa del Laboratorio"), MINES("Zona de Minas"), GLASS("Cristales Falsos"),
        CART("Sillas"), FLOOR("Fiesta de Bloques"), COOKIE("Juego de la Galleta"),
        PUZZLE("Fiebre por Rompecabezas"), MINER("Minero"), PAINT("Suelo Colorido"),
        WALL("Muro de Colores"), CHICKEN("Cazador de Pollos"), SHEEP("Pastor de Ovejas");
        public final String title;
        Mode(String title){this.title=title;}
    }
    private static String key(String s){
        return PgScoreboard.normalize(PgScoreboard.strip(s)).replaceAll("\\s+","");
    }
    public static Mode identify(String name){
        String k=key(name);
        if(k.equals("oneinthechamber")||k.equals("oitc(oneinthechamber)"))return Mode.OITC;
        if(k.equals("juegodesillas"))return Mode.CART;
        if(k.equals("blockparty"))return Mode.FLOOR;
        if(k.equals("puzzle")||k.equals("rompecabezas"))return Mode.PUZZLE;
        if(k.equals("quake"))return Mode.QUAKE;
        for(Mode m:Mode.values())if(key(m.title).equals(k))return m;
        return null;
    }
    static String tool(String block){
        if(block.matches("dirt|grass|gravel|sand|clay"))return "Pala";
        if(block.matches("log2?|planks|bookshelf|wooden_slab"))return "Hacha";
        if(block.matches("stone|cobblestone|stonebrick|.*_ore"))return "Pico";
        return "Herramienta sin identificar";
    }
    static String match(int block,int meta,int state){
        if(block<=0||meta<0)return "Selecciona un bloque de color";
        if(state<=0)return "Sin bloque de referencia";
        return PgBlocks.blockOf(state)==block && PgBlocks.metaOf(state)==meta?"Coincide":"No coincide";
    }
    static String dye(int color){
        String[] colors={"blanco","naranja","magenta","celeste","amarillo","lima","rosa","gris",
            "gris claro","cian","violeta","azul","marrón","verde","rojo","negro"};
        return color<0||color>=colors.length?"sin color":colors[color];
    }
    static String blockHint(Mode mode,String block){
        switch(mode){
            case LAB:return tool(block)+" / "+block;
            case MINER:return block.endsWith("_ore")?"Mineral: "+block.replace("_ore",""):"Sin mineral en la mira";
            case GLASS:return block.contains("glass")?"Vidrio / resistencia desconocida":"Busca una plataforma de vidrio";
            case MINES:return block.contains("pressure_plate")||block.equals("tripwire")||block.equals("tnt")?"Trampa visible":"Sin trampa identificada";
            case COOKIE:return block.contains("clay")||block.equals("wool")?"Figura / "+block:"Busca el panel de la figura";
            default:return block;
        }
    }
    private static int count(PgPlayer.Stack[] bar,String id){
        int total=0;
        for(PgPlayer.Stack stack:bar)if(stack!=null&&id.equals(stack.name))total+=stack.count;
        return total;
    }
    private static String describe(Mode m,Object p){
        PgPlayer.Stack[] bar=PgPlayer.hotbar();
        int slot=MinecraftWrapper.getHotbarSlot();
        PgPlayer.Stack held=slot<0||slot>=bar.length?null:bar[slot];
        String item=held==null||held.name==null?"":held.name;
        int id=held==null?-1:held.blockId,meta=held==null?-1:held.blockMeta;
        switch(m){
            case ARENA:return String.format(Locale.ROOT,"Salud %.1f / 20",MinecraftWrapper.getEntityHealth(p));
            case OITC:return (item.equals("bow")?"Arco listo":"Selecciona el arco")+" / Flechas en barra: "+count(bar,"arrow");
            case QUAKE:return !item.endsWith("_hoe")?"Selecciona la azada":
                MinecraftWrapper.getPointedPlayerName()==null?"Azada lista":"Mira: "+MinecraftWrapper.getPointedPlayerName();
            case SNOW:return "Bolas en barra: "+count(bar,"snowball")+(item.equals("snowball")?" / En mano":"");
            case TNT:return count(bar,"tnt")>0?"TNT en barra / revisa el tiempo":"Sin TNT en barra / revisa casco";
            case FALL:return String.format(Locale.ROOT,"Altura %.1f / caída %.2f bloques por tick",PgPlayer.y(p),Math.max(0,-PgPlayer.motion(p)[1]));
            case CART:
                if(PgPlayer.isRiding(p))return "Ya estás a bordo";
                int free=0;
                for(Object cart:PgPlayer.minecarts())if(!PgPlayer.isDead(cart)&&PgPlayer.riddenBy(cart)==null)free++;
                return "Vagonetas libres cargadas: "+free;
            case CHICKEN:
                if(!PgMobs.ready()||!PgSelf.ready())return "Datos no disponibles";
                return "Pollos: "+PgMobs.chickens().size()+" / Carga: "+(item.equals("bow")?Math.min(20,PgSelf.useDuration(p)):0)+"/20";
            case SHEEP:
                if(!PgMobs.ready())return "Datos no disponibles";
                Object target=MinecraftWrapper.getPointedEntity();
                if(target==null||!PgMobs.sheep().contains(target))return "Apunta a una oveja";
                int fleece=PgMobs.fleece(target);
                return PgMobs.sheared(target)?"Ya esquilada":fleece==14?"Roja / evita esquilar":"Lana: "+dye(fleece);
            case FLOOR:
                int below=PgBlocks.state((int)Math.floor(PgPlayer.x(p)),(int)Math.floor(PgPlayer.y(p)-.05),(int)Math.floor(PgPlayer.z(p)));
                return "Bajo tus pies / "+match(id,meta,below);
            default:break;
        }
        int[] pos=MinecraftWrapper.getPointedBlockPos();
        if(pos==null)return "Apunta a un bloque";
        int state=PgBlocks.state(pos[0],pos[1],pos[2]);
        String block=PgBlocks.nameOfId(PgBlocks.blockOf(state));
        switch(m){
            case WALL:return "En la mira / "+match(id,meta,state);
            case PAINT:return !item.equals("golden_hoe")?"Selecciona la azada de oro":"Suelo / "+PgBlocks.describe(state);
            case PUZZLE:return PgBlocks.describe(state)+" / "+match(id,meta,state);
            default:return blockHint(m,block);
        }
    }
    private volatile String[] card;
    private volatile long until;
    public void clear(){card=null;until=0;}
    public void update(Mode mode,Object player){
        if(mode==null||player==null||!PgPlayer.ready()||!PgBlocks.ready()||MinecraftWrapper.getWorld()==null){clear();return;}
        PgBlocks.beginTick();
        card=new String[]{mode.title,describe(mode,player)};
        until=System.nanoTime()+600000000L;
    }
    public void render(){
        String[] lines=card;
        if(lines==null||System.nanoTime()-until>=0||MinecraftWrapper.isGuiOpen())return;
        float pad=SoftHud.padX(1),h=SoftHud.rowHeight(1),limit=ScreenScale.width()-24-2*pad;
        if(limit<100)return;
        String line=lines[1].replaceAll("[\\r\\n]"," ");
        if(line.length()>96)line=line.substring(0,96);
        while(line.length()>1&&SoftHud.textWidth(line,1)>limit)line=line.substring(0,line.length()-1);
        SoftHud.background(12,54,2*pad+Math.max(SoftHud.textWidth(lines[0],1),SoftHud.textWidth(line,1)),2*h,1,88,1);
        SoftHud.segment(12+pad,54,lines[0],0xffccadff,1,1,true);
        SoftHud.segment(12+pad,54+h,line,0xfff3f1ff,1,1,true);
    }
}

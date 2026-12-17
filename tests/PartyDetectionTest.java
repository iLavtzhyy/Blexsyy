import com.destroy.module.impl.partygames.PartyGame;
import com.destroy.module.impl.partygames.PgScoreboard;
public class PartyDetectionTest {
    static void check(String text, PartyGame expected) {
        if (PgScoreboard.classify(text)!=expected) throw new AssertionError(text);
    }
    public static void main(String[] args) {
        check("Fiesta de Bloques",PartyGame.BLOCK_PARTY);
        check("Suelo Colorido",PartyGame.FLOOR_PAINT);
        check("Muro de Colores",PartyGame.COLOR_WALL);
        check("Fiebre por Rompecabezas",PartyGame.PUZZLE);
        check("Juego de la Galleta",PartyGame.COOKIE);
        check("Sillas",PartyGame.CHAIRS);
        check("QuakeCraft",PartyGame.QUAKE);
        check("Guerra de Nieve",PartyGame.SNOW_WAR);
        check("Cristales Falsos",PartyGame.GLASS_BRIDGE);
        check("Pastor de Ovejas",PartyGame.SHEEP);
        check("Cazador de Pollos",PartyGame.CHICKENS);
        check("Caída Libre",PartyGame.FREE_FALL);
        check("Zona de Minas",PartyGame.MINEFIELD);
        check("desconocido",PartyGame.NONE);
        PgScoreboard.Sidebar sb=new PgScoreboard.Sidebar();
        sb.lines.add("Juego:"); sb.lines.add(""); sb.lines.add("Suelo Colorido");
        if (!"Suelo Colorido".equals(PgScoreboard.gameName(sb))) throw new AssertionError("split scoreboard");
        System.out.println("PASS: 14 classifications and split scoreboard");
    }
}

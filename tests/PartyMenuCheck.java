import com.destroy.module.impl.PartyGamesModule;
import com.destroy.module.impl.partygames.RoundVisuals;
import com.destroy.module.setting.BooleanSetting;
import com.destroy.module.setting.Setting;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class PartyMenuCheck {
    private static final String[] TEN = {
        "Paintball", "Spleef", "PizzaSpleef", "Parkour", "Semáforo",
        "Zona Rápida", "Zeus Dice", "Pozo de Agua", "Cortacésped", "Cazador de Granja"
    };

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static BooleanSetting at(List<Setting> rows, int index, String expected) {
        Setting row = rows.get(index);
        check(row instanceof BooleanSetting && row.isVisible(), "Hidden or invalid: " + expected);
        check(expected.equals(row.getName()), "Row " + index + ": " + row.getName() + " != " + expected);
        return (BooleanSetting) row;
    }

    public static void main(String[] args) {
        PartyGamesModule module = new PartyGamesModule();
        List<Setting> rows = module.getSettings();
        check("PartyGames".equals(module.getName()), "Wrong card");
        check(RoundVisuals.primaryCount() == TEN.length, "Unexpected primary group");
        check(RoundVisuals.NAMES.length == 28, "Expected 28 HUD choices");
        Set<String> keys = new HashSet<>();
        int hudCount = 0;
        for (Setting row : rows) {
            String key = row.getName();
            check(keys.add(key.toLowerCase(Locale.ROOT)), "Duplicate: " + key);
            if (key.startsWith("HUD · ")) hudCount++;
        }
        check(hudCount == 28, "Duplicate or missing HUD choices");
        at(rows, 0, "Fiesta de Bloques ESP");
        at(rows, 1, "Suelo Colorido");
        at(rows, TEN.length + 2, "ColorWall");
        int extrasStart = rows.indexOf(module.getSetting("Logs")) + 1;
        check(extrasStart > TEN.length + 2, "Missing original settings");
        for (int i = 0; i < RoundVisuals.NAMES.length; i++) {
            String label = i < TEN.length ? TEN[i] : RoundVisuals.NAMES[i];
            String key = "HUD · " + label;
            int index = i < TEN.length ? i + 2 : extrasStart + i - TEN.length;
            BooleanSetting choice = at(rows, index, key);
            check(module.getSetting(key) == choice, "Wrong preference key: " + key);
            check(choice.isEnabled(), "Incorrect initial state: " + key);
        }
        for (int i = 0; i < TEN.length; i++) {
            BooleanSetting choice = at(rows, i + 2, "HUD · " + TEN[i]);
            choice.toggle();
            for (int j = 0; j < TEN.length; j++) {
                BooleanSetting other = at(rows, j + 2, "HUD · " + TEN[j]);
                check(other.isEnabled() == (i != j), "Switch conflict: " + TEN[i] + " / " + TEN[j]);
            }
            choice.toggle();
        }
        System.out.println("PASS PartyGames settings: 10 independent switches, 28 HUD choices, original order and keys");
    }
}

package data.console.commands;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.ModSpecAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.loading.WeaponSpecAPI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import org.lazywizard.console.BaseCommand;
import org.lazywizard.console.CommonStrings;
import org.lazywizard.console.Console;

/**
 * wwa_AllWeapons [amount]: adds [amount] (default 20) of every Weird and Wicked Arsenal weapon to the
 * player fleet's cargo. The list is built at runtime from the weapon specs this mod loaded, so new
 * weapons are picked up automatically. Built-in system weapons (AI hint SYSTEM) are skipped.
 *
 * Loaded by Console Commands as a loose script; kept to plain Java (no generics, lambdas or
 * for-each over collections) so the game's script compiler accepts it.
 */
public class WWA_AllWeapons implements BaseCommand
{
    private static final String MOD_ID = "weird_and_wicked_arsenal";
    private static final int DEFAULT_AMOUNT = 20;

    public CommandResult runCommand(String args, CommandContext context)
    {
        if (!context.isInCampaign())
        {
            Console.showMessage(CommonStrings.ERROR_CAMPAIGN_ONLY);
            return CommandResult.WRONG_CONTEXT;
        }

        int amount = DEFAULT_AMOUNT;
        String trimmed = args.trim();
        if (trimmed.length() > 0)
        {
            try
            {
                amount = Integer.parseInt(trimmed);
            }
            catch (NumberFormatException ex)
            {
                return CommandResult.BAD_SYNTAX;
            }
            if (amount <= 0) return CommandResult.BAD_SYNTAX;
        }

        List ids = getWeaponIds();
        if (ids.isEmpty())
        {
            Console.showMessage("No Weird and Wicked Arsenal weapons found. Is the mod enabled?");
            return CommandResult.ERROR;
        }

        CargoAPI cargo = Global.getSector().getPlayerFleet().getCargo();
        StringBuffer added = new StringBuffer();
        for (Iterator it = ids.iterator(); it.hasNext(); )
        {
            String id = (String) it.next();
            cargo.addWeapons(id, amount);
            if (added.length() > 0) added.append(", ");
            added.append(id);
        }

        Console.showMessage("Added " + amount + " of each of " + ids.size()
                + " Weird and Wicked Arsenal weapons to the player fleet's cargo:\n" + added);
        return CommandResult.SUCCESS;
    }

    /** Ids of every mountable weapon whose spec comes from this mod, sorted. */
    private static List getWeaponIds()
    {
        List result = new ArrayList();
        for (Iterator it = Global.getSettings().getAllWeaponSpecs().iterator(); it.hasNext(); )
        {
            WeaponSpecAPI spec = (WeaponSpecAPI) it.next();
            ModSpecAPI source = spec.getSourceMod();
            if (source == null || !MOD_ID.equals(source.getId())) continue;
            if (spec.getAIHints().contains(WeaponAPI.AIHints.SYSTEM)) continue;
            result.add(spec.getWeaponId());
        }
        Collections.sort(result);
        return result;
    }
}

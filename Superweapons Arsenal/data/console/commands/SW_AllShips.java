package data.console.commands;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.ModSpecAPI;
import com.fs.starfarer.api.campaign.FleetDataAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.FleetEncounterContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import org.lazywizard.console.BaseCommand;
import org.lazywizard.console.CommonStrings;
import org.lazywizard.console.Console;

/**
 * sw_AllShips: adds one of every Superweapons Arsenal hull to the player fleet, fitted with its
 * default loadout. The hulls are found at runtime from the hull specs this mod loaded.
 *
 * Default loadout = the hull's codex variant if it has one, else the first stock variant the game
 * lists for that hull, else the empty hull. Modules, stations, fighters and auto-generated (D)
 * hulls are skipped.
 *
 * Loaded by Console Commands as a loose script; kept to plain Java for the game's script compiler.
 */
public class SW_AllShips implements BaseCommand
{
    private static final String MOD_ID = "superweapons";

    public CommandResult runCommand(String args, CommandContext context)
    {
        if (!context.isInCampaign())
        {
            Console.showMessage(CommonStrings.ERROR_CAMPAIGN_ONLY);
            return CommandResult.WRONG_CONTEXT;
        }

        List hullIds = new ArrayList();
        for (Iterator it = Global.getSettings().getAllShipHullSpecs().iterator(); it.hasNext(); )
        {
            ShipHullSpecAPI spec = (ShipHullSpecAPI) it.next();
            ModSpecAPI source = spec.getSourceMod();
            if (source == null || !MOD_ID.equals(source.getId())) continue;
            if (spec.isDefaultDHull()) continue;
            if (spec.getHullSize() == ShipAPI.HullSize.FIGHTER) continue;
            if (spec.getHints().contains(ShipHullSpecAPI.ShipTypeHints.MODULE)
                    || spec.getHints().contains(ShipHullSpecAPI.ShipTypeHints.STATION)) continue;
            hullIds.add(spec.getHullId());
        }
        Collections.sort(hullIds);

        if (hullIds.isEmpty())
        {
            Console.showMessage("No Superweapons Arsenal hulls found. Is the mod enabled?");
            return CommandResult.ERROR;
        }

        FleetDataAPI fleet = Global.getSector().getPlayerFleet().getFleetData();
        Random random = new Random();
        StringBuffer added = new StringBuffer();
        int total = 0;
        for (Iterator it = hullIds.iterator(); it.hasNext(); )
        {
            String hullId = (String) it.next();
            String variantId = getDefaultVariantId(hullId);
            try
            {
                FleetMemberAPI member = Global.getFactory().createFleetMember(FleetMemberType.SHIP, variantId);
                FleetEncounterContext.prepareShipForRecovery(member, true, true, true, 1f, 1f, random);
                fleet.addFleetMember(member);
                if (added.length() > 0) added.append(", ");
                added.append(hullId).append(" (").append(variantId).append(")");
                total++;
            }
            catch (Exception ex)
            {
                Console.showException("Failed to create " + variantId + " for hull " + hullId, ex);
            }
        }

        Console.showMessage("Added " + total + " Superweapons Arsenal ships to the player fleet:\n" + added);
        return total > 0 ? CommandResult.SUCCESS : CommandResult.ERROR;
    }

    private static String getDefaultVariantId(String hullId)
    {
        ShipHullSpecAPI spec = Global.getSettings().getHullSpec(hullId);
        String codex = spec.getCodexVariantId();
        if (codex != null && Global.getSettings().doesVariantExist(codex)) return codex;

        List variants = Global.getSettings().getHullIdToVariantListMap().getList(hullId);
        if (variants != null)
        {
            for (Iterator it = variants.iterator(); it.hasNext(); )
            {
                String id = (String) it.next();
                if (!Global.getSettings().doesVariantExist(id)) continue;
                ShipVariantAPI variant = Global.getSettings().getVariant(id);
                if (!variant.isEmptyHullVariant()) return id;
            }
        }
        return hullId + "_Hull";
    }
}

package data.console.commands;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.ModSpecAPI;
import com.fs.starfarer.api.campaign.FleetDataAPI;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.FleetEncounterContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.lazywizard.console.BaseCommand;
import org.lazywizard.console.CommonStrings;
import org.lazywizard.console.Console;

/**
 * sw_AllVariants: adds one ship of every fitted variant that Superweapons Arsenal ships in
 * data/variants (the mission/showcase loadouts, including the ones on vanilla hulls).
 *
 * Variant specs don't record which mod they came from, so candidates are variants whose id starts
 * with "sw_" or that the game lists for one of this mod's hulls; each is then confirmed by loading
 * data/variants/<id>.variant from this mod's own folder. Empty hull variants are skipped.
 *
 * Loaded by Console Commands as a loose script; kept to plain Java for the game's script compiler.
 */
public class SW_AllVariants implements BaseCommand
{
    private static final String MOD_ID = "superweapons";

    public CommandResult runCommand(String args, CommandContext context)
    {
        if (!context.isInCampaign())
        {
            Console.showMessage(CommonStrings.ERROR_CAMPAIGN_ONLY);
            return CommandResult.WRONG_CONTEXT;
        }

        List ids = getVariantIds();
        if (ids.isEmpty())
        {
            Console.showMessage("No Superweapons Arsenal variants found. Is the mod enabled?");
            return CommandResult.ERROR;
        }

        FleetDataAPI fleet = Global.getSector().getPlayerFleet().getFleetData();
        Random random = new Random();
        StringBuffer added = new StringBuffer();
        int total = 0;
        for (Iterator it = ids.iterator(); it.hasNext(); )
        {
            String id = (String) it.next();
            try
            {
                FleetMemberAPI member = Global.getFactory().createFleetMember(FleetMemberType.SHIP, id);
                FleetEncounterContext.prepareShipForRecovery(member, true, true, true, 1f, 1f, random);
                fleet.addFleetMember(member);
                if (added.length() > 0) added.append(", ");
                added.append(id);
                total++;
            }
            catch (Exception ex)
            {
                Console.showException("Failed to create variant " + id, ex);
            }
        }

        Console.showMessage("Added " + total + " Superweapons Arsenal variants to the player fleet:\n" + added);
        return total > 0 ? CommandResult.SUCCESS : CommandResult.ERROR;
    }

    private static List getVariantIds()
    {
        // Candidates: every "sw_" variant, plus every variant the game lists for one of our hulls.
        Set candidates = new HashSet();
        for (Iterator it = Global.getSettings().getAllVariantIds().iterator(); it.hasNext(); )
        {
            String id = (String) it.next();
            if (id.startsWith("sw_")) candidates.add(id);
        }
        for (Iterator it = Global.getSettings().getAllShipHullSpecs().iterator(); it.hasNext(); )
        {
            ShipHullSpecAPI spec = (ShipHullSpecAPI) it.next();
            ModSpecAPI source = spec.getSourceMod();
            if (source == null || !MOD_ID.equals(source.getId())) continue;
            List forHull = Global.getSettings().getHullIdToVariantListMap().getList(spec.getHullId());
            if (forHull != null) candidates.addAll(forHull);
        }

        List result = new ArrayList();
        for (Iterator it = candidates.iterator(); it.hasNext(); )
        {
            String id = (String) it.next();
            if (id.endsWith("_Hull") || !Global.getSettings().doesVariantExist(id)) continue;
            ShipVariantAPI variant = Global.getSettings().getVariant(id);
            if (variant.isEmptyHullVariant() || variant.isFighter()) continue;
            if (isInThisMod(id)) result.add(id);
        }
        Collections.sort(result);
        return result;
    }

    private static boolean isInThisMod(String variantId)
    {
        try
        {
            return Global.getSettings().loadJSON("data/variants/" + variantId + ".variant", MOD_ID) != null;
        }
        catch (Exception ex)
        {
            return false;
        }
    }
}

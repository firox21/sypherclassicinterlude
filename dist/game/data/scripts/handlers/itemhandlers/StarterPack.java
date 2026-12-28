package handlers.itemhandlers;

import java.util.List;

import org.syphercore.gameserver.model.ExtractableProduct;
import org.syphercore.gameserver.model.actor.Playable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.variables.PlayerVariables;

/**
 * @date May 3, 2026
 */
public class StarterPack extends ExtractableItems {
	public @Override final boolean useItem(final Playable playable, final Item item, final boolean forceUse) {
		if (!super.useItem(playable, item, forceUse))
			return false;
		return true;
	}

	protected @Override final boolean checkConds(final Player player, final Item item, final List<ExtractableProduct> items) {
		final ItemTemplate template = item.getTemplate();
		final int level = player.getLevel();
		final int minLevel = template.getStatSet().getInt("starterpack_min_level", 0);
		if (minLevel > 0 && level < minLevel) {
			player.sendMessage(String.format("You must be at least level %d to use this item.", minLevel));
			return false;
		}
		final int maxLevel = template.getStatSet().getInt("starterpack_max_level", 0);
		if (maxLevel > 0 && level > maxLevel) {
			player.sendMessage("Starter Pack can only be opened up to level 20.");
			return false;
		}
		final boolean oneTime = template.getStatSet().getBoolean("starterpack_onetime", false);
		String checkVar = null;
		if (oneTime) {
			checkVar = template.getStatSet().getString("starterpack_var");
			if (player.getVariables().getBoolean(checkVar, false)) {
				player.sendMessage("You have already received the starter pack.");
				return false;
			}
		}
		if (!super.checkConds(player, item, items))
			return false;
		if (oneTime) {
			final PlayerVariables vars = player.getVariables();
			vars.set(checkVar, true);
			vars.storeMe();
		}
		return true;
	}
}

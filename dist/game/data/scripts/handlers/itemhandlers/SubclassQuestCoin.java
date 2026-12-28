package handlers.itemhandlers;

import org.syphercore.gameserver.handler.IItemHandler;
import org.syphercore.gameserver.instancemanager.QuestManager;
import org.syphercore.gameserver.model.actor.Playable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.InventoryUpdate;

/**
 * @author Dorn
 */
public class SubclassQuestCoin implements IItemHandler {
	private static final int Q_FATES_WHISPER = 234;
	private static final int Q_MIMIRS_ELIXIR = 235;

	@Override
	public boolean useItem(final Playable playable, final Item item, final boolean forceUse) {
		final Player player = playable.asPlayer();
		if (player == null) {
			return false;
		}

		final Quest q234 = QuestManager.getInstance().getQuest(Q_FATES_WHISPER);
		final Quest q235 = QuestManager.getInstance().getQuest(Q_MIMIRS_ELIXIR);
		if ((q234 == null) || (q235 == null)) {
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}

		final QuestState st234 = q234.getQuestState(player, true);
		final QuestState st235 = q235.getQuestState(player, true);
		if (st234.isCompleted() && st235.isCompleted()) {
			player.sendMessage("You have already completed the subclass prerequisite quests.");
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}

		if (!st234.isCompleted()) {
			q234.removeRegisteredQuestItems(player);
			st234.setState(State.COMPLETED);
		}
		if (!st235.isCompleted()) {
			q235.removeRegisteredQuestItems(player);
			st235.setState(State.COMPLETED);
		}

		player.sendMessage("Subclass prerequisite quests are now marked complete.");

		final Item removed = player.getInventory().destroyItem("SubclassQuestCoin", item, player, null);
		final InventoryUpdate iu = new InventoryUpdate();
		iu.addRemovedItem(removed);
		player.sendInventoryUpdate(iu);
		return true;
	}
}

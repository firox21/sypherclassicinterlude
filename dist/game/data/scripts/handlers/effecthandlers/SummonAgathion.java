package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.effects.AbstractEffect;
import org.emrgcore.gameserver.model.events.EventDispatcher;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.creature.player.OnPlayerSummonAgathion;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.network.serverpackets.ExUserInfoCubic;

/**
 * Summon Agathion effect implementation.
 * 
 */
public class SummonAgathion extends AbstractEffect {
	private final int _npcId;

	public SummonAgathion(final StatSet params) {
		if (params.isEmpty())
			throw new IllegalArgumentException(getClass().getSimpleName() + ": must have parameters.");

		_npcId = params.getInt("npcId", 0);
	}

	public @Override final boolean isInstant() {
		return true;
	}

	public @Override void instant(final Creature effector, final Creature effected, final Skill skill, final Item item) {
		if (!(effected instanceof final Player player))
			return;
		player.setAgathionId(_npcId);
		player.sendPacket(new ExUserInfoCubic(player));
		player.broadcastCharInfo();
		if (!EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_SUMMON_AGATHION))
			return;
		EventDispatcher.getInstance().notifyEventAsync(new OnPlayerSummonAgathion(player, _npcId));
	}
	
	public final int getNpcId() {
		return _npcId;
	}
}
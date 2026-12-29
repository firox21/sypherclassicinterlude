package handlers.voicedcommandhandlers;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.syphercore.gameserver.geoengine.GeoEngine;
import org.syphercore.gameserver.handler.IVoicedCommandHandler;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * Ranged Next Target.<br>
 * .targetnext2 selects the nearest attackable target within {@value #RANGE}, the next nearest one when pressed again.<br>
 * .nexttarget switches what it looks for, monsters or players (the client sends it on Ctrl+T).
 */
public class NextTarget implements IVoicedCommandHandler
{
	private static final int RANGE = 1400;
	private static final String PLAYERS_VAR = "NEXT_TARGET_PC";
	private static final String[] VOICED_COMMANDS =
	{
		"targetnext2",
		"nexttarget"
	};
	
	@Override
	public boolean useVoicedCommand(String command, Player player, String params)
	{
		if (command.equals("nexttarget"))
		{
			final boolean players = !player.getVariables().getBoolean(PLAYERS_VAR, false);
			player.getVariables().set(PLAYERS_VAR, players);
			final String text = "Change next target: '" + (players ? "PC" : "Monster") + "'";
			player.sendPacket(new ExShowScreenMessage(text, ExShowScreenMessage.TOP_CENTER, 3000));
			player.sendMessage(text);
		}
		else if (!player.isDead() && !player.isFakeDeath() && !player.isControlBlocked())
		{
			selectTarget(player);
		}
		return true;
	}
	
	/**
	 * Selects the next target within range, going from the nearest to the farthest.
	 * @param player the player who is looking for a target
	 */
	public static void selectTarget(Player player)
	{
		final boolean players = player.getVariables().getBoolean(PLAYERS_VAR, false);
		final List<Creature> targets = World.getInstance().getVisibleObjectsInRange(player, Creature.class, RANGE).stream() //
			.filter(creature -> isValidTarget(player, creature, players)) //
			.sorted(Comparator.comparingDouble(player::calculateDistance3D)) //
			.collect(Collectors.toList());
		if (targets.isEmpty())
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		player.setTarget(targets.get((targets.indexOf(player.getTarget()) + 1) % targets.size()));
	}
	
	private static boolean isValidTarget(Player player, Creature creature, boolean players)
	{
		if (players ? !creature.isPlayer() : !creature.isMonster())
		{
			return false;
		}
		
		if (creature.isAlikeDead() || creature.isInvisible() || !creature.isTargetable())
		{
			return false;
		}
		
		if (players)
		{
			final Player other = creature.asPlayer();
			if ((player.isInParty() && player.getParty().containsPlayer(other)) //
				|| ((player.getClanId() > 0) && (player.getClanId() == other.getClanId())) //
				|| ((player.getAllyId() > 0) && (player.getAllyId() == other.getAllyId())))
			{
				return false;
			}
		}
		
		return GeoEngine.getInstance().canSeeTarget(player, creature);
	}
	
	@Override
	public String[] getVoicedCommandList()
	{
		return VOICED_COMMANDS;
	}
}

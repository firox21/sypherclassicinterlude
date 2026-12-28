package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.data.xml.SkillData;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.PacketLogger;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.ValidateLocation;
import org.syphercore.gameserver.util.Broadcast;
import org.syphercore.gameserver.util.Util;

/**
 * Format:(ch) dddddc
 */
public class RequestExMagicSkillUseGround extends ClientPacket
{
	private int _x;
	private int _y;
	private int _z;
	private int _skillId;
	private boolean _ctrlPressed;
	private boolean _shiftPressed;
	
	@Override
	protected void readImpl()
	{
		_x = readInt();
		_y = readInt();
		_z = readInt();
		_skillId = readInt();
		_ctrlPressed = readInt() != 0;
		_shiftPressed = readByte() != 0;
	}
	
	@Override
	protected void runImpl()
	{
		// Get the current Player of the player
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		// Get the level of the used skill
		final int level = player.getSkillLevel(_skillId);
		if (level <= 0)
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		// Get the Skill template corresponding to the skillID received from the client
		final Skill skill = SkillData.getInstance().getSkill(_skillId, level);
		
		// Check the validity of the skill
		if (skill != null)
		{
			player.setCurrentSkillWorldPosition(new Location(_x, _y, _z));
			
			// normally magicskilluse packet turns char client side but for these skills, it doesn't (even with correct target)
			player.setHeading(Util.calculateHeadingFrom(player.getX(), player.getY(), _x, _y));
			Broadcast.toKnownPlayers(player, new ValidateLocation(player));
			player.useMagic(skill, null, _ctrlPressed, _shiftPressed);
		}
		else
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			PacketLogger.warning("No skill found with id " + _skillId + " and level " + level + " !!");
		}
	}
}

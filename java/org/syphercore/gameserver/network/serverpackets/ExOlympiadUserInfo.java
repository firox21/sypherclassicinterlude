package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.Config;
import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.olympiad.Olympiad;
import org.syphercore.gameserver.model.olympiad.Participant;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExOlympiadUserInfo extends ServerPacket
{
	private final Player _player;
	private Participant _par = null;
	private int _curHp;
	private int _maxHp;
	private int _curCp;
	private int _maxCp;
	
	public ExOlympiadUserInfo(Player player)
	{
		_player = player;
		if (_player != null)
		{
			_curHp = (int) _player.getCurrentHp();
			_maxHp = _player.getMaxHp();
			_curCp = (int) _player.getCurrentCp();
			_maxCp = _player.getMaxCp();
		}
		else
		{
			_curHp = 0;
			_maxHp = 100;
			_curCp = 0;
			_maxCp = 100;
		}
	}
	
	public ExOlympiadUserInfo(Participant par)
	{
		_par = par;
		_player = par.getPlayer();
		if (_player != null)
		{
			_curHp = (int) _player.getCurrentHp();
			_maxHp = _player.getMaxHp();
			_curCp = (int) _player.getCurrentCp();
			_maxCp = _player.getMaxCp();
		}
		else
		{
			_curHp = 0;
			_maxHp = 100;
			_curCp = 0;
			_maxCp = 100;
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_OLYMPIAD_USER_INFO.writeId(this, buffer);
		if (_player != null)
		{
			buffer.writeByte(_player.getOlympiadSide());
			buffer.writeInt(_player.getObjectId());
			buffer.writeString((Config.OLYMPIAD_HIDE_NAMES && _player.isInOlympiadMode()) ? _player.getAppearance().getVisibleName() : _player.getName());
			buffer.writeInt(_player.getClassId().getId());
		}
		else
		{
			buffer.writeByte(_par.getSide());
			buffer.writeInt(_par.getObjectId());
			buffer.writeString((Config.OLYMPIAD_HIDE_NAMES && (_player != null) && _player.isInOlympiadMode()) ? Olympiad.getHiddenDisplayName(_par.getSide()) : _par.getName());
			buffer.writeInt(_par.getBaseClass());
		}
		buffer.writeInt(_curHp);
		buffer.writeInt(_maxHp);
		buffer.writeInt(_curCp);
		buffer.writeInt(_maxCp);
	}
}

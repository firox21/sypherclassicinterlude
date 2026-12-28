package org.syphercore.gameserver.model.actor.tasks.attackable;

import org.syphercore.gameserver.model.actor.Attackable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;

public class OnKillNotifyTask implements Runnable
{
	private final Attackable _attackable;
	private final Quest _quest;
	private final Player _killer;
	private final boolean _isSummon;
	
	public OnKillNotifyTask(Attackable attackable, Quest quest, Player killer, boolean isSummon)
	{
		_attackable = attackable;
		_quest = quest;
		_killer = killer;
		_isSummon = isSummon;
	}
	
	@Override
	public void run()
	{
		if ((_quest != null) && (_attackable != null) && (_killer != null))
		{
			_quest.notifyKill(_attackable, _killer, _isSummon);
		}
	}
}

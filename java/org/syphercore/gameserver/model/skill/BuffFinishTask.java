package org.syphercore.gameserver.model.skill;

import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicInteger;

import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.enums.SkillFinishType;
import org.syphercore.gameserver.model.actor.Creature;

public class BuffFinishTask
{
	private final Map<BuffInfo, AtomicInteger> _buffInfos = new ConcurrentHashMap<>();
	private ScheduledFuture<?> _task = null;
	private boolean _stopped = false;
	
	private class BuffFinishRunnable implements Runnable
	{
		@Override
		public void run()
		{
			for (Entry<BuffInfo, AtomicInteger> entry : _buffInfos.entrySet())
			{
				final BuffInfo info = entry.getKey();
				final Creature effected = info.getEffected();
				if ((effected != null) && (entry.getValue().incrementAndGet() > info.getAbnormalTime()))
				{
					ThreadPool.execute(() -> effected.getEffectList().stopSkillEffects(SkillFinishType.NORMAL, info.getSkill().getId()));
				}
			}
		}
	}
	
	public synchronized void removeBuffInfo(BuffInfo info)
	{
		_buffInfos.remove(info);
		
		if (_buffInfos.isEmpty() && (_task != null))
		{
			_task.cancel(true);
			_task = null;
		}
	}
	
	public synchronized void addBuffInfo(BuffInfo info)
	{
		_buffInfos.put(info, new AtomicInteger());
		
		if ((_task == null) && !_stopped)
		{
			_task = ThreadPool.scheduleAtFixedRate(new BuffFinishRunnable(), 0, 1000);
		}
	}
	
	public synchronized void start()
	{
		_stopped = false;
		
		if (!_buffInfos.isEmpty() && (_task == null))
		{
			_task = ThreadPool.scheduleAtFixedRate(new BuffFinishRunnable(), 0, 1000);
		}
	}
	
	public synchronized void stop()
	{
		_stopped = true;
		
		if (_task != null)
		{
			_task.cancel(true);
		}
	}
}

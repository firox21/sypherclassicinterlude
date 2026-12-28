package org.syphercore.gameserver.model.events.timers;

/**
 * @param <T>
 */
@FunctionalInterface
public interface IEventTimerEvent<T>
{
	/**
	 * notified upon timer execution method.
	 * @param holder
	 */
	void onTimerEvent(TimerHolder<T> holder);
}

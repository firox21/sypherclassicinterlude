package org.syphercore.gameserver.model.events.timers;

/**
 * @param <T>
 */
@FunctionalInterface
public interface IEventTimerCancel<T>
{
	/**
	 * Notified upon timer cancellation.
	 * @param holder
	 */
	void onTimerCancel(TimerHolder<T> holder);
}

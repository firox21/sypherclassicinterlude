package org.syphercore.gameserver.util;

import java.util.Calendar;

import org.syphercore.commons.util.Rnd;

public final class GrandBossScheduleUtil
{
	private static final int ANTHARAS = 29068;
	private static final int VALAKAS = 29028;
	private static final String VAR_NEXT_DRAGON = "DRAGON_WEEKLY_NEXT";

	private GrandBossScheduleUtil()
	{
	}

	public static long nextSaturday20h(final int randomMinutes)
	{
		return nextWeekdayAt( Calendar.SATURDAY, 20, 0, randomMinutes);
	}

	public static long nextSunday20h(final int randomMinutes)
	{
		return nextWeekdayAt(Calendar.SUNDAY, 20, 0, randomMinutes);
	}

	private static long nextWeekdayAt(final int dayOfWeek, final int hour, final int minute, final int randomMinutes)
	{
		final Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, hour);
		cal.set(Calendar.MINUTE, minute);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		final int currentDow = cal.get(Calendar.DAY_OF_WEEK);
		int daysUntil = dayOfWeek - currentDow;
		if ((daysUntil < 0) || ((daysUntil == 0) && (cal.getTimeInMillis() <= System.currentTimeMillis())))
		{
			daysUntil += 7;
		}
		cal.add(Calendar.DAY_OF_YEAR, daysUntil);
		if (randomMinutes > 0)
		{
			cal.add(Calendar.MINUTE, Rnd.get(-randomMinutes, randomMinutes));
		}
		if (cal.getTimeInMillis() <= System.currentTimeMillis())
		{
			cal.add(Calendar.WEEK_OF_YEAR, 1);
		}
		return cal.getTimeInMillis();
	}

	public static int getNextDragonBossId()
	{
		final String next = org.syphercore.gameserver.instancemanager.GlobalVariablesManager.getInstance().getString(VAR_NEXT_DRAGON, "ANTHARAS");
		return "VALAKAS".equalsIgnoreCase(next) ? VALAKAS : ANTHARAS;
	}

	public static void setNextDragonBossId(final int bossId)
	{
		org.syphercore.gameserver.instancemanager.GlobalVariablesManager.getInstance().set(VAR_NEXT_DRAGON, bossId == VALAKAS ? "VALAKAS" : "ANTHARAS");
	}

	public static void toggleNextDragonBossId(final int killedBossId)
	{
		setNextDragonBossId(killedBossId == ANTHARAS ? VALAKAS : ANTHARAS);
	}

	public static boolean isDragonBossTurn(final int bossId)
	{
		return getNextDragonBossId() == bossId;
	}
}

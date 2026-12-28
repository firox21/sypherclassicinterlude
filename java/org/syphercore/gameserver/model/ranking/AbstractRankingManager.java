package org.syphercore.gameserver.model.ranking;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;

import org.syphercore.Config;
import org.syphercore.commons.threads.ThreadPool;

/**
 * @date April 15, 2026
 */
public abstract class AbstractRankingManager {
	protected static final Logger LOGGER = Logger.getLogger(AbstractRankingManager.class.getName());

	protected final Map<Integer, RankerTemplate> rankers = new ConcurrentHashMap<>();

	private final AtomicBoolean updating = new AtomicBoolean();
	private final AtomicBoolean dailyUpdating = new AtomicBoolean();

	protected ScheduledFuture<?> updateDbTask;
	protected ScheduledFuture<?> reCalcRanksTask;
	protected volatile boolean needReCalcRanks = true;

	protected long recalcDelay() {
		return TimeUnit.MINUTES.toMillis(Config.RANKING_UPDATE_INTERVAL_MINUTES);
	}

	protected abstract void loadFromDb();

	protected abstract void doReCalcRanks();

	protected abstract Map<Integer, RankerTemplate> loadIntoMap();

	protected boolean additionalUpdatingCheck() {
		return false;
	}

	protected int rankingCount() {
		return rankers.size();
	}

	public boolean isUpdating() {
		return updating.get() || dailyUpdating.get() || additionalUpdatingCheck();
	}

	public void load() {
		doReCalcRanks();
		scheduleReCalcIfNeeded();
		final int count = rankingCount();
		if (count > 0)
		{
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + count + " ranking info(s)");
		}
	}

	protected final boolean beginUpdate() {
		return needReCalcRanks && updating.compareAndSet(false, true);
	}

	protected final void endUpdate() {
		needReCalcRanks = false;
		updating.set(false);
	}

	protected final boolean tryBeginUpdating() {
		return updating.compareAndSet(false, true);
	}

	protected final void finishUpdating() {
		updating.set(false);
	}

	protected void scheduleReCalcIfNeeded() {
		needReCalcRanks = true;
		if (reCalcRanksTask == null)
			reCalcRanksTask = ThreadPool.scheduleAtFixedRate(this::doReCalcRanks, recalcDelay(), recalcDelay());
	}

	protected static <T> List<T> personalSubList(final List<T> list, final T item) {
		if (item == null)
			return Collections.emptyList();
		final int pos = list.indexOf(item);
		if (pos >= 0)
			return list.subList(Math.max(pos - 10, 0), Math.min(pos + 11, list.size()));
		return Collections.emptyList();
	}

	protected static <T> List<T> limitedSubList(final List<T> list, final int maxSize) {
		return list.size() <= maxSize ? list : list.subList(0, maxSize);
	}

	public final Map<Integer, RankerTemplate> getRankers() {
		return rankers;
	}

	public final RankerTemplate getRanker(int charId) {
		return rankers.get(charId);
	}

	public final List<RankerTemplate> getTopRankers(final int topCount) {
		return limitedSubList(rankers.values().stream().sorted((a, b) -> Integer.compare(b.getValueCount(), a.getValueCount())).toList(), topCount);
	}

	public List<RankerTemplate> getRankersForPage(final int page, final int perPage) {
		final List<RankerTemplate> sortedRankers = rankers.values().stream().sorted((a, b) -> Integer.compare(b.getValueCount(), a.getValueCount())).toList();
		final int offset = (page - 1) * perPage;
		if (offset >= sortedRankers.size())
			return Collections.emptyList();
		return sortedRankers.subList(offset, Math.min(offset + perPage, sortedRankers.size()));
	}

	public final int getTotalPages(final int perPage) {
		return (int) Math.ceil((double) rankers.size() / perPage);
	}
}
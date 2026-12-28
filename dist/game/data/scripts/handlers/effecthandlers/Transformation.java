package handlers.effecthandlers;

import java.util.ArrayList;
import java.util.List;

import org.syphercore.commons.util.Rnd;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * Transformation effect implementation.
 * 
 */
public class Transformation extends AbstractEffect {
	private final List<Integer> _id;

	public Transformation(final StatSet params) {
		final String ids = params.getString("transformationId", null);
		if (ids != null && !ids.isEmpty()) {
			_id = new ArrayList<>();
			for (final String id : ids.split(";")) {
				_id.add(Integer.parseInt(id));
			}
		}
		else {
			_id = List.of();
		}
	}

	public @Override final boolean canStart(final Creature effector, final Creature effected, final Skill skill) {
		return !effected.isDoor();
	}

	public @Override void onStart(final Creature effector, final Creature effected, final Skill skill, final Item item) {
		if (_id.isEmpty())
			return;
		effected.transform(_id.get(Rnd.get(_id.size())).intValue(), true);
	}

	public @Override void onExit(final Creature effector, final Creature effected, final Skill skill) {
		effected.stopTransformation(false);
	}

	public final List<Integer> getTransformationIds() {
		return _id;
	}

	public final int getFirstTransformationId() {
		return _id.isEmpty() ? 0 : _id.getFirst();
	}
}
package org.syphercore.gameserver.handler;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.scripting.ScriptEngineManager;

public class EffectHandler
{
	
	private final Map<String, Function<StatSet, AbstractEffect>> _effectHandlerFactories = new HashMap<>();
	
	public void registerHandler(String name, Function<StatSet, AbstractEffect> handlerFactory)
	{
		_effectHandlerFactories.put(name, handlerFactory);
	}
	
	public Function<StatSet, AbstractEffect> getHandlerFactory(String name)
	{
		return _effectHandlerFactories.get(name);
	}
	
	public int size()
	{
		return _effectHandlerFactories.size();
	}
	
	public void executeScript()
	{
		try
		{
			ScriptEngineManager.getInstance().executeScript(ScriptEngineManager.getEffectMasterHandlerFile());
		}
		catch (Exception e)
		{
			throw new Error("Problems while running EffectMasterHandler", e);
		}
	}
	
	private static class SingletonHolder
	{
		protected static final EffectHandler INSTANCE = new EffectHandler();
	}
	
	public static EffectHandler getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
}

package org.syphercore.gameserver.model.interfaces;

/**
 * @param <T>
 */
public interface IParameterized<T>
{
	T getParameters();
	
	void setParameters(T set);
}

package org.syphercore.gameserver.scripting.java;

import java.util.logging.Logger;

public class ScriptingClassLoader extends ClassLoader
{
	public static final Logger LOGGER = Logger.getLogger(ScriptingClassLoader.class.getName());
	
	private Iterable<ScriptingOutputFileObject> _compiledClasses;
	
	ScriptingClassLoader(ClassLoader parent, Iterable<ScriptingOutputFileObject> compiledClasses)
	{
		super(parent);
		_compiledClasses = compiledClasses;
	}
	
	void removeCompiledClasses()
	{
		_compiledClasses = null;
	}

	@Override
	protected synchronized Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException
	{
		// Prefer freshly-compiled scripts over parent classpath.
		if (name.startsWith("handlers."))
		{
			try
			{
				final Class<?> c = findClass(name);
				if (resolve)
				{
					resolveClass(c);
				}
				return c;
			}
			catch (ClassNotFoundException e)
			{
				// fallback to parent
			}
		}
		return super.loadClass(name, resolve);
	}
	
	@Override
	protected Class<?> findClass(String name) throws ClassNotFoundException
	{
		for (ScriptingOutputFileObject compiledClass : _compiledClasses)
		{
			if (compiledClass.getJavaName().equals(name))
			{
				final byte[] classBytes = compiledClass.getJavaData();
				return defineClass(name, classBytes, 0, classBytes.length);
			}
		}
		return super.findClass(name);
	}
}

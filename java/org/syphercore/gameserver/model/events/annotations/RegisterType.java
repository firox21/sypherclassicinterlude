package org.syphercore.gameserver.model.events.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.syphercore.gameserver.model.events.ListenerRegisterType;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RegisterType
{
	ListenerRegisterType value();
}

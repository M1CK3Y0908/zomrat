package dev.m1ckey.zombies.event;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method as an event listener for {@link EventBus#subscribe(Object)}.
 *
 * <p>Requirements (validated at registration, never during dispatch): the method must be declared
 * on the subscribed class, take exactly one parameter that implements {@link Event}, and return
 * {@code void}. This is the direct replacement for the legacy {@code @EventTarget}, including the
 * default priority.</p>
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Subscribe {

    byte value() default EventPriority.MEDIUM;
}

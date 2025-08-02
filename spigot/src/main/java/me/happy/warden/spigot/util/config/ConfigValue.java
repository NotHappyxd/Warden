package me.happy.warden.spigot.util.config;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface ConfigValue {

    String path();

    String[] comment() default "";
}

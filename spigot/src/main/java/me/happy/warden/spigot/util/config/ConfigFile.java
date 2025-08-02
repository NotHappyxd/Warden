package me.happy.warden.spigot.util.config;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface ConfigFile {

    String name();

    String[] comment() default {};
}

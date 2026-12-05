package com.guilu.annotation;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface MFTask {
    @AliasFor("name")
    String value() default "";
    @AliasFor("value")
    String name() default "";
    // cron表达式
    String cron() default "";
    //默认不自动启动任务
    boolean startup() default false;
    String schedulerType() default "DEFAULT";
}

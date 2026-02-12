package com.epam.rd.autocode.spring.project.conf;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN = "\u001B[36m";

    @Pointcut("execution(* com.epam.rd.autocode.spring.project.service..*(..))")
    public void servicePackage() {}

    @Pointcut("execution(* com.epam.rd.autocode.spring.project.controller..*(..))")
    public void controllerPackage() {}

    @Before("controllerPackage()")
    public void logBeforeController(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        Object[] args = joinPoint.getArgs();

        log.info(CYAN + ">> HTTP REQUEST: {}.{}() | ARGS: {}" + RESET,
                className, methodName, Arrays.toString(args));
    }

    @AfterReturning(pointcut = "servicePackage()", returning = "result")
    public void logAfterServiceSuccess(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();

        if (result != null && result.toString().length() > 1000) {
            log.info(GREEN + "<< SERVICE SUCCESS: {}.{}() | RESULT: [Large Object]" + RESET,
                    className, methodName);
        } else {
            log.info(GREEN + "<< SERVICE SUCCESS: {}.{}() | RESULT: {}" + RESET,
                    className, methodName, result);
        }
    }

    @AfterThrowing(pointcut = "servicePackage() || controllerPackage()", throwing = "exception")
    public void logException(JoinPoint joinPoint, Throwable exception) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();

        log.error(RED + "!! EXCEPTION in {}.{}() | MESSAGE: {}" + RESET,
                className, methodName, exception.getMessage());
    }

    @Around("servicePackage()")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Object proceed = joinPoint.proceed();
        long executionTime = System.currentTimeMillis() - start;

        if (executionTime > 200) {
            log.warn(YELLOW + "## SLOW METHOD DETECTED: {} took {} ms" + RESET,
                    joinPoint.getSignature().toShortString(), executionTime);
        }

        return proceed;
    }
}
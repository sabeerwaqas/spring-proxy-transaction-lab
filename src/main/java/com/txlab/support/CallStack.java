package com.txlab.support;

import java.util.Arrays;
import java.util.List;

/**
 * The call path that led to the current line, keeping only Spring AOP/transaction frames and lab frames.
 * Read it bottom-up: the last entries are the callers, the first entry is the method that asked.
 * This is the same information you see in the IDE's "Frames" view at a breakpoint.
 */
public final class CallStack {

    private CallStack() {
    }

    public static List<String> interestingFrames() {
        return Arrays.stream(new Throwable().getStackTrace())
                .skip(1) // this method
                .filter(f -> f.getClassName().startsWith("org.springframework.aop")
                        || f.getClassName().startsWith("org.springframework.transaction")
                        || f.getClassName().startsWith("com.txlab"))
                .map(f -> simpleName(f.getClassName()) + "." + f.getMethodName())
                .toList();
    }

    private static String simpleName(String className) {
        return className.substring(className.lastIndexOf('.') + 1);
    }
}

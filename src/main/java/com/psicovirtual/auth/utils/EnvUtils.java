package com.psicovirtual.auth.utils;

import java.util.Arrays;

import static com.psicovirtual.auth.utils.Constants.LOCAL_ENV;
import static com.psicovirtual.auth.utils.Constants.TEST_ENV;

public class EnvUtils {

    public static boolean isRunningLocal(String [] environment){
        return Arrays.stream(environment).anyMatch(t -> LOCAL_ENV.equalsIgnoreCase(t) || TEST_ENV.equalsIgnoreCase(t));
    }
}

package studio.java.base.util;

import com.rapid.util.reflect.Reflect;

import org.openjdk.tools.javac.comp.AttrContext;
import org.openjdk.tools.javac.comp.Env;

import org.openjdk.tools.javac.util.Context;

import java.util.Collection;

public final class EnvUtils {

    @SuppressWarnings("unchecked")
    public static Env<AttrContext>[] getEnvs(Context context) {
        Collection<Env<AttrContext>> values =
                Reflect.on("org.openjdk.tools.javac.comp.TypeEnvs")
                        .call("instance", context)
                        .call("values").get();
        return values.toArray(new Env[0]);
    }

}

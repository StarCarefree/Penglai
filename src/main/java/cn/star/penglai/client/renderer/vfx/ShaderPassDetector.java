package cn.star.penglai.client.renderer.vfx;

import java.lang.reflect.Method;
import java.util.function.BooleanSupplier;

public final class ShaderPassDetector {
    private static final String[] IRIS_API_CLASSES = {
            "net.irisshaders.iris.api.v0.IrisApi",
            "net.coderbot.iris.api.v0.IrisApi"
    };
    private static final BooleanSupplier SHADOW_QUERY = buildShadowQuery();

    private ShaderPassDetector() {
    }

    private static BooleanSupplier buildShadowQuery() {
        for (String className : IRIS_API_CLASSES) {
            try {
                Class<?> apiClass = Class.forName(className, false, ShaderPassDetector.class.getClassLoader());
                Method getInstance = apiClass.getMethod("getInstance");
                Object instance = getInstance.invoke(null);
                if (instance == null) {
                    continue;
                }
                Method isShadow = apiClass.getMethod("isRenderingShadowPass");
                return () -> {
                    try {
                        return Boolean.TRUE.equals(isShadow.invoke(instance));
                    } catch (Throwable ignored) {
                        return false;
                    }
                };
            } catch (Throwable ignored) {
            }
        }
        return () -> false;
    }

    // 禁止按帧缓存：同一帧内阴影阶段与主画面先后执行
    public static boolean isShadowPass() {
        return SHADOW_QUERY.getAsBoolean();
    }
}

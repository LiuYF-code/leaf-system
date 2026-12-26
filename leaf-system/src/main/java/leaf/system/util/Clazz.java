
package leaf.system.util;

import leaf.system.core.SysLog;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.concurrent.Executor;
import java.util.concurrent.ForkJoinPool;

/**
 * 系统-反射操作工具类
 *
 * @author LiuYF
 */
public class Clazz {
    private final Object obj;

    /**
     * 基本类型与包装类型映射
     */
    private static final Class<?>[][] PRIMITIVE_TYPES = {
            {boolean.class, Boolean.class},
            {byte.class, Byte.class},
            {short.class, Short.class},
            {char.class, Character.class},
            {int.class, Integer.class},
            {long.class, Long.class},
            {float.class, Float.class},
            {double.class, Double.class}
    };

    /**
     * 构造对象
     *
     * @param classPath 类路径
     * @param params 构造参数
     */
    public Clazz(String classPath, Object... params) {
        this(createInstance(classPath, params));
    }

    /**
     * 通过已有对象创建
     */
    public Clazz(Object obj) {
        if (obj == null) {
            throw new IllegalArgumentException("实例对象不能为 null");
        }
        this.obj = obj;
    }

    /**
     * 获取对象
     */
    public Object getObject() {
        return obj;
    }

    /**
     * 统一反射调用
     *
     * @param target 类对象或实例对象
     * @param methodName 方法名称
     * @param params 方法参数
     * @return 方法执行结果
     */
    public static Object invoke(Object target, String methodName, Object... params) {
        try {
            Class<?> clazz;
            Object instance;

            if (target instanceof Class<?>) {
                // 静态方法
                clazz = (Class<?>) target;
                instance = null;
            } else {
                // 实例方法（也允许通过实例调用静态方法）
                clazz = target.getClass();
                instance = target;
            }

            Method method = findMethod(clazz, methodName, params);
            method.setAccessible(true);
            return method.invoke(instance, params);
        } catch (Exception e) {
            throw handleException("反射调用失败: " + methodName, e);
        }
    }

    /**
     * 调用实例方法
     *
     * @param methodName 方法名称
     * @param params 入参
     * @return 方法执行结果
     */
    public Object invoke(String methodName, Object... params) {
        try {
            Method method = findMethod(obj.getClass(), methodName, params);
            method.setAccessible(true);
            return method.invoke(obj, params);
        } catch (Exception e) {
            throw handleException("实例方法调用失败: " + methodName, e);
        }
    }

    /**
     * 调用静态方法
     *
     * @param classPath 类路径
     * @param methodName 方法名称
     * @param params 入参
     * @return 方法执行结果
     */
    public static Object invokeStatic(
            String classPath,
            String methodName,
            Object... params) {
        try {
            Class<?> clazz = Class.forName(classPath);
            Method method = findMethod(clazz, methodName, params);

            if (!Modifier.isStatic(method.getModifiers())) {
                throw new IllegalArgumentException("目标方法不是静态方法: " + methodName);
            }

            method.setAccessible(true);
            return method.invoke(null, params);
        } catch (Exception e) {
            throw handleException("静态方法调用失败: " + classPath + "." + methodName, e);
        }
    }

    /**
     * 根据完整方法路径调用静态方法
     * 例如：java.lang.Math.max
     *
     * @param methodPath 方法路径
     * @param params 入参
     * @return 方法执行结果
     */
    public static Object invokeStaticByMethodPath(String methodPath, Object... params) {
        if (methodPath == null || !methodPath.contains(".")) {
            throw new IllegalArgumentException("方法路径不合法");
        }

        int index = methodPath.lastIndexOf(".");

        String classPath = methodPath.substring(0, index);
        String methodName = methodPath.substring(index + 1);
        return invokeStatic(classPath, methodName, params);
    }

    /**
     * 创建线程调用静态方法
     *
     * @param classPath 类路径
     * @param methodName 方法名称
     * @param params 入参
     */
    public static void threadMethod(
            String classPath,
            String methodName,
            Object... params) {
        threadMethod(ForkJoinPool.commonPool(), classPath, methodName, params);
    }

    /**
     * 使用指定线程池调用静态方法
     *
     * @param executor 指定线程池
     * @param classPath 类路径
     * @param methodName 方法名称
     * @param params 入参
     */
    public static void threadMethod(
            Executor executor,
            String classPath,
            String methodName,
            Object... params) {
        executor.execute(() -> invokeStatic(classPath, methodName, params));
    }

    /**
     * 根据完整方法路径调用 Spring Bean 方法
     *
     * @param methodPath 方法完整路径
     * @param params 入参
     * @return 方法执行结果
     */
    public static Object invokeSpring(String methodPath, Object... params) {
        for (Object p : params) {
            System.out.println(p);
        }
        int index = methodPath.lastIndexOf(".");

        if (index <= 0 || index == methodPath.length() - 1) {
            throw new IllegalArgumentException("方法路径不合法: " + methodPath);
        }

        String classPath = methodPath.substring(0, index);
        String methodName = methodPath.substring(index + 1);
        System.out.println(classPath);
        System.out.println(methodName);

        try {
            Class<?> clazz = Class.forName(classPath);
            // 根据类型获取 Spring Bean
            Object bean = SpringContextHolder.getBean(clazz);
            // 统一反射调用
            return invoke(bean, methodName, params);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("没有找到类: " + classPath, e);
        }
    }

    /**
     * 创建对象
     *
     * @param classPath 类路径
     * @param params 入参
     */
    private static Object createInstance(String classPath, Object... params) {
        try {
            Class<?> clazz = Class.forName(classPath);
            Constructor<?> constructor = findConstructor(clazz, params);
            constructor.setAccessible(true);
            return constructor.newInstance(params);
        } catch (Exception e) {
            throw handleException("实例化类失败: " + classPath, e);
        }
    }

    /**
     * 查找匹配的构造器
     *
     * @param clazz 类
     * @param params 入参
     */
    private static Constructor<?> findConstructor(Class<?> clazz, Object... params) {
        for (Constructor<?> constructor : clazz.getDeclaredConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();

            if (matchParameters(types, params)) {
                return constructor;
            }
        }
        throw new IllegalArgumentException("没有找到匹配的构造器: " + clazz.getName());
    }

    /**
     * 查找方法
     * 支持父类、接口、基本类型包装类匹配
     */
    private static Method findMethod(
            Class<?> clazz,
            String methodName,
            Object... params) {
        Class<?> current = clazz;

        while (current != null) {
            for (Method method : current.getDeclaredMethods()) {
                if (
                        method.getName().equals(methodName) &&
                        matchParameters(method.getParameterTypes(), params)
                ) {
                    return method;
                }
            }
            current = current.getSuperclass();
        }
        throw new IllegalArgumentException("没有找到匹配的方法: " + clazz.getName() + "." + methodName);
    }

    /**
     * 判断参数是否匹配
     */
    private static boolean matchParameters(
            Class<?>[] parameterTypes,
            Object... params) {
        if (parameterTypes.length != params.length) {
            return false;
        }

        for (int i = 0; i < parameterTypes.length; i++) {
            if (params[i] == null) {
                if (parameterTypes[i].isPrimitive()) {
                    return false;
                }
                continue;
            }

            Class<?> parameterType = wrap(parameterTypes[i]);
            Class<?> actualType = params[i].getClass();

            if (!parameterType.isAssignableFrom(actualType)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 基本类型转换为包装类型
     */
    private static Class<?> wrap(Class<?> clazz) {

        if (!clazz.isPrimitive()) {
            return clazz;
        }

        for (Class<?>[] types : PRIMITIVE_TYPES) {
            if (types[0] == clazz) {
                return types[1];
            }
        }

        return clazz;
    }

    /**
     * 统一异常处理
     */
    private static RuntimeException handleException(String message, Exception e) {
        SysLog.error(message + "\n" + SysLog.getException(e));
        return new RuntimeException(message, e);
    }
}

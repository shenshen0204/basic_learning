import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

/**
 * 自定义注解：标记需要非空检查的字段或参数
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@interface NotNull {
    String message() default "字段不能为空";
}

/**
 * 自定义异常：参数非法时抛出
 */
class IllegalParamException extends Exception {
    public IllegalParamException(String msg) {
        super(msg);
    }
}

/**
 * 泛型接口：定义数据处理器规范
 *
 * @param <T> 输入数据类型
 * @param <R> 返回结果类型
 */
interface DataProcessor<T, R> {
    R process(T input) throws IllegalParamException;
}

/**
 * 泛型工具类：提供通用的数据校验与转换能力
 *
 * 泛型擦除说明：
 * 1. 编译期：GenericUtil<T> 中的 T 是“参数化类型”，编译器会做类型检查
 * 2. 编译后：字节码中 T 被擦除为 Object（无界泛型）或第一个上界（有界泛型）
 * 3. 运行时：JVM 不知道 T 的具体类型，不能 new T()、不能 T.class
 * 4. 桥方法：编译器生成桥方法保证多态，开发者无感知
 */
public class GenericDemo {

    /**
     * 泛型工具类（只含静态方法，不实例化）
     */
    public static class GenericUtil {

        /**
         * 泛型方法：校验对象非空并返回原对象
         */
        public static <T> T requireNotNull(@NotNull T obj) throws IllegalParamException {
            if (obj == null) {
                throw new IllegalParamException("对象不能为空");
            }
            return obj;
        }

        /**
         * 泛型方法：安全类型转换（编译期检查，运行期强转）
         * 这就是泛型擦除带来的限制之一：无法在运行时拿到 T 的 Class
         */
        @SuppressWarnings("unchecked")
        public static <T> T cast(Object obj) {
            return (T) obj; // 编译后这里就是 (Object) 强转
        }
    }

    /**
     * 接口实现类：字符串转整数
     */
    public static class StringToIntProcessor
            implements DataProcessor<String, Integer> {

        @Override
        public Integer process(String input) throws IllegalParamException {
            input = GenericUtil.requireNotNull(input);

            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                throw new IllegalParamException("字符串无法转为整数: " + input);
            }
        }
    }

    public static void main(String[] args) {
        try {
            DataProcessor<String, Integer> processor =
                    new StringToIntProcessor();

            Integer result = processor.process("123");
            System.out.println("处理结果: " + result);

            // 演示泛型擦除：运行时无法区分 List<String> 和 List<Integer>
            Class<?> c1 = new java.util.ArrayList<String>().getClass();
            Class<?> c2 = new java.util.ArrayList<Integer>().getClass();
            System.out.println("泛型擦除验证: " + (c1 == c2));

        } catch (IllegalParamException e) {
            System.err.println("业务异常: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("系统异常: " + e.getMessage());
        }
    }
}
package cn.xunyu.utils;
import cn.xunyu.exception.BusinessException;

/**
 * 思路:在需要参数校验的地方,调用AssertUtils的相关方法
 * 传入参数和错误信息,即可抛出BusinessException异常
 * 该异常会被全局异常处理器捕获,并返回给前端错误信息
 *
 * @author xunyu
 * @date 2025/11/6 21:15
 * @description: 断言工具类，用于验证输入参数是否符合预期。
 */
public class AssertUtils {
    
    /**
     * 断言对象不为空
     * 若为空,则抛出异常
     *
     * @param object  断言对象
     * @param message 错误信息
     */
    public static void notNull (Object object, String message) {
        if (object == null) {
            throw new BusinessException(message);
        }
    }
    
    /**
     * 断言对象为空
     * 若不为空,则抛出异常
     *
     * @param object  断言对象
     * @param message 错误信息
     */
    public static void isNull (Object object, String message) {
        if (object!= null) {
            throw new BusinessException(message);
        }
    }
    
    /**
     * 断言字符串不为空
     * 若为null或者空字符串,则抛出异常
     *
     * @param text    断言字符串
     * @param message 错误信息
     */
    public static void hasText (String text, String message) {
        if (text == null || text.trim()
                .isEmpty()) {
            throw new BusinessException(message);
        }
    }
    
    /**
     * 断言条件为真
     * 若传入的表达式为false,则抛出异常
     *
     * @param expression 断言表达式
     * @param message    错误信息
     */
    public static void isTrue (Boolean expression, String message) {
        if (!expression) {
            throw new BusinessException(message);
        }
    }
    
    /**
     * 断言条件为假
     * 若传入的表达式为true,则抛出异常
     *
     * @param expression 断言表达式
     * @param message    错误信息
     */
    public static void isFalse (Boolean expression, String message) {
        if (expression) {
            throw new BusinessException(message);
        }
    }
    
    /**
     * 断言数值大于0
     * 若传入的数值小于等于0,或者为null,则抛出异常
     *
     * @param number  断言数值
     * @param message 错误信息
     */
    public static void greaterThanZero (Number number, String message) {
        if (number == null || number.doubleValue() <= 0) {
            throw new BusinessException(message);
        }
    }
    
    /**
     * 断言数值大于等于0
     * 若传入的数值小于0,或者为null,则抛出异常
     *
     * @param number  断言数值
     * @param message 错误信息
     */
    public static void notNegative (Number number, String message) {
        if (number == null || number.doubleValue() < 0) {
            throw new BusinessException(message);
        }
    }
    
    /**
     * 断言对象不相等
     * 若传入的对象相等,则抛出异常
     *
     * @param object1 断言对象1
     * @param object2 断言对象2
     * @param message 错误信息
     */
    public static void notEquals (Object object1, Object object2,
                                  String message) {
        if (object1 == null || object1 == object2) {
            throw new BusinessException(message);
        }
    }
    
    /**
     * 断言两个数字相等
     * 若传入的数字不相等,则抛出异常
     *
     * @param number1 断言数字1
     * @param number2 断言数字2
     * @param message 错误信息
     */
    public static void equals (Number number1, Number number2,
                               String message) {
        if (number1 == null || number2 == null || number1.doubleValue() != number2.doubleValue()) {
            throw new BusinessException(message);
        }
    }
    
    /**
     * 断言两字符串相等
     * 若传入的字符串不相等,则抛出异常
     *
     * @param text1   断言字符串1
     * @param text2   断言字符串2
     * @param message 错误信息
     */
    public static void equals (String text1, String text2,
                               String message) {
        if (text1 == null || text2 == null || !text1.equals(text2)) {
            throw new BusinessException(message);
        }
    }
}

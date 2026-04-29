package top.sjh.week04.handler;


import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import top.sjh.week04.common.Result;
import top.sjh.week04.exception.BusinessException;

import java.util.StringJoiner;

@RestControllerAdvice
public class GlobalExceptionHandler {

/**处理参数校验异常
* @param e 参数校验异常
* @return 错误信息
*/
@ExceptionHandler(MethodArgumentNotValidException.class)
public Result<?> handleValidException(MethodArgumentNotValidException e) {
    StringJoiner sj = new StringJoiner("; ");
    for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
        sj.add(fieldError.getDefaultMessage());
       }

    return Result.error(400, sj.toString());
}
/**
 *处理业务异常
 * @param e 业务异常
 * @return 错误信息
 */
    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException (BusinessException e){
        return Result.error(e.getCode(), e.getMessage());
       }
    /**
     *处理其他异常
     * @param e 异常
     * @return 错误信息
     */
    @ExceptionHandler(Exception.class)
    public Result<?> handleException (Exception e){
        e.printStackTrace();
        return Result.error(500, "服务器异常,请稍后重试");
    }


}

package com.guilu.serverClient.RequestPoint;

import com.guilu.exception.BusinessException.BadDataException;
import com.guilu.exception.RequestException.BadRequestException;
import com.guilu.instance.InstanceManager;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

@Aspect
@RequiredArgsConstructor
public class PointInterceptor {
    private final InstanceManager instanceManager;
    @Around("within(com.guilu.serverClient.RequestPoint.*)")
    public Object validRequest(ProceedingJoinPoint point) throws Throwable {
        HttpServletRequest request = null;
        Object[] args = point.getArgs();
        for (int i = args.length - 1;i>=0;i--) {
            Object arg = args[i];
            if(arg instanceof HttpServletRequest request1){
                request = request1;
                if(instanceManager.valiRequest(request)){
                    return point.proceed(args);
                } else {
                    throw new BadRequestException("非法访问节点"+request.getRequestURI());
                }
            }
        }
        throw new BadDataException(
                "RequestPoint 方法缺少 HttpServletRequest 参数: "
                        + point.getSignature());
    }
}

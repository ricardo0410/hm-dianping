package com.hmdp.interceptor;

import com.hmdp.dto.UserDTO;
import com.hmdp.entity.User;
import com.hmdp.utils.UserHolder;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class LoginInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //1.获取session
        HttpSession session = request.getSession();
        //2.获取session中的user
        Object user=session.getAttribute("user");
        //3.判断用户存在与否
        if (user==null){
            //4.用户不存在，拦截
            return false;
        }

        //5.存在，将用户信息存放到ThreadLocal
        User user1=(User)user;
        UserDTO userDTO = UserDTO.builder()
                .id(user1.getId())
                .icon(user1.getIcon())
                .nickName(user1.getNickName())
                .build();

        UserHolder.saveUser(userDTO);
        //6.放行
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        //移除用户
        UserHolder.removeUser();
    }
}

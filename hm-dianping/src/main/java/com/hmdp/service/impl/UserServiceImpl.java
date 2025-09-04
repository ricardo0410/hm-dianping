package com.hmdp.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.dto.LoginFormDTO;
import com.hmdp.dto.Result;
import com.hmdp.entity.User;
import com.hmdp.mapper.UserMapper;
import com.hmdp.service.IUserService;
import com.hmdp.utils.RegexUtils;
import com.hmdp.utils.SystemConstants;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Override
    public Result sendCode(String phone, HttpSession session) {
        //1.检验手机号格式是否正确
        if (RegexUtils.isPhoneInvalid(phone)) {
            //2.手机号不正确，返回错误格式
            return Result.fail("手机号格式错误！");
        }

        //3.生成验证码
        String code = RandomUtil.randomNumbers(6);

        //4.将验证码保存到session中
        session.setAttribute("code",code);

        //5.发送验证码
        log.debug("发送验证码成功，验证码为："+code);

        //返回
        return Result.ok();
    }

    @Override
    public Result login(LoginFormDTO loginForm, HttpSession session) {
        //1.检验手机号
        if (RegexUtils.isPhoneInvalid(loginForm.getPhone())) {
            //手机号不正确，返回错误格式
            return Result.fail("手机号格式错误！");
        }
        //2.检验验证码
        Object cacheCode = session.getAttribute("code");
        String code=loginForm.getCode();
        if (cacheCode==null||!cacheCode.equals(code)){
            //验证码不正确，返回错误
            return Result.fail("验证码错误！");
        }

        //3.根据手机号查询用户
        User user = query().eq("phone", loginForm.getPhone()).one();

        //4.不存在，注册用户
        if (user==null){
            //新建用户并保存到数据库
            user=createUserWithPhone(loginForm.getPhone());
        }
        //5.保存到session
        session.setAttribute("user",user);

        return Result.ok();
    }

    private User createUserWithPhone(String phone) {
        User user = User.builder()
                .phone(phone)
                .nickName(SystemConstants.USER_NICK_NAME_PREFIX + RandomUtil.randomString(6))
                .build();
        save(user);
        return user;
    }
}

package com.sky.service.impl;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.constant.MessageConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.User;
import com.sky.exception.LoginFailedException;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.UserMapper;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import com.sky.vo.UserLoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final String LOG_ADDRESS = "https://api.weixin.qq.com/sns/jscode2session";
    private static final String GRANT_TYPE = "authorization_code";

    @Autowired
    private WeChatProperties weChatProperties;
    @Autowired
    private UserMapper userMapper;

    @Override
    public UserLoginVO login(UserLoginDTO userLoginDTO) {
        String openId =getOpenId(userLoginDTO.getCode());
        if(openId == null) throw new LoginFailedException(MessageConstant.LOGIN_FAILED);
        User user = userMapper.queryByOpenId(openId);
        // 查询是否为新用户，如果不是就注册
        if(user == null){
            User newUser = new User().builder()
                .openid(openId).createTime(LocalDateTime.now()).build();
            userMapper.insert(newUser);
        }
        return new UserLoginVO().builder().id(user.getId()).openid(openId).build();
    }
    private String getOpenId(String code){
        Map<String,String> map = new HashMap<>();
        map.put("appid",weChatProperties.getAppid());
        map.put("secret",weChatProperties.getSecret());
        map.put("js_code",code);
        map.put("grant_type",GRANT_TYPE);
        String json = HttpClientUtil.doGet(LOG_ADDRESS, map);
        JSONObject jsonObject = new JSONObject(json);
        return jsonObject.getStr("openid");
    }
    public User queryById(Long id){
        return userMapper.queryById(id);
    }
}

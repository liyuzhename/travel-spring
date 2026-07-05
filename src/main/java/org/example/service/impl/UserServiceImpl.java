package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.*;
import org.example.entity.User;
import org.example.exception.BusinessException;
import org.example.mapper.UserMapper;
import org.example.service.EmailService;
import org.example.service.UserService;
import org.example.util.JwtUtil;
import org.example.util.PasswordUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final StringRedisTemplate redisTemplate;
    private final EmailService emailService;

    private static final String RESET_CODE_PREFIX = "forget:code:";
    private static final long CODE_TTL_MINUTES = 5L;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public User register(UserRegisterRequest request) {
        log.info("用户注册开始，用户名: {}", request.getUsername());
        
        // 1. 至少需要提供邮箱或手机号中的一个
        if (!StringUtils.hasText(request.getEmail()) && !StringUtils.hasText(request.getPhone())) {
            log.warn("注册失败：未提供邮箱或手机号");
            throw new BusinessException("邮箱和手机号至少需要提供一个");
        }
        
        // 2. 一次性校验用户名、邮箱、手机号是否已存在（优化数据库查询）
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername())
                .or(StringUtils.hasText(request.getEmail()), w -> w.eq(User::getEmail, request.getEmail()))
                .or(StringUtils.hasText(request.getPhone()), w -> w.eq(User::getPhone, request.getPhone()));
        
        User existUser = userMapper.selectOne(wrapper);
        if (existUser != null) {
            if (existUser.getUsername().equals(request.getUsername())) {
                log.warn("注册失败：用户名已存在 - {}", request.getUsername());
                throw new BusinessException("用户名已存在");
            }
            if (StringUtils.hasText(request.getEmail()) && request.getEmail().equals(existUser.getEmail())) {
                log.warn("注册失败：邮箱已被注册 - {}", request.getEmail());
                throw new BusinessException("邮箱已被注册");
            }
            if (StringUtils.hasText(request.getPhone()) && request.getPhone().equals(existUser.getPhone())) {
                log.warn("注册失败：手机号已被注册 - {}", request.getPhone());
                throw new BusinessException("手机号已被注册");
            }
        }
        
        // 3. 创建用户对象
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(PasswordUtil.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname() : request.getUsername());
        user.setRole(0);   // 默认角色：普通用户
        user.setStatus(1); // 默认状态：正常
        user.setGender(0); // 默认性别：未知
        
        // 4. 保存到数据库
        int result = userMapper.insert(user);
        if (result <= 0) {
            log.error("注册失败：数据库插入失败 - {}", request.getUsername());
            throw new BusinessException("注册失败，请稍后重试");
        }
        
        log.info("用户注册成功，用户ID: {}, 用户名: {}", user.getId(), user.getUsername());
        
        // 5. 返回用户信息（不包含密码）
        user.setPassword(null);
        return user;
    }
    
    @Override
    public UserLoginResponse login(UserLoginRequest request) {
        log.info("用户登录尝试，账号: {}", request.getAccount());
        
        // 1. 根据账号查询用户（账号可能是用户名、邮箱或手机号）
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(User::getUsername, request.getAccount())
                .or().eq(User::getEmail, request.getAccount())
                .or().eq(User::getPhone, request.getAccount()));
        
        User user = userMapper.selectOne(wrapper);
        
        // 2. 校验用户是否存在
        if (user == null) {
            log.warn("登录失败：账号不存在 - {}", request.getAccount());
            throw new BusinessException("账号或密码错误");
        }
        
        // 3. 校验用户状态
        if (user.getStatus() == 0) {
            log.warn("登录失败：账号已被禁用 - {}", request.getAccount());
            throw new BusinessException("账号已被禁用，请联系管理员");
        }
        
        // 4. 校验密码
        if (!PasswordUtil.matches(request.getPassword(), user.getPassword())) {
            log.warn("登录失败：密码错误 - {}", request.getAccount());
            throw new BusinessException("账号或密码错误");
        }
        
        // 5. 生成Token（含角色信息）
        Integer role = user.getRole() != null ? user.getRole() : 0;
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), role);
        
        log.info("用户登录成功，用户ID: {}, 用户名: {}, 角色: {}", user.getId(), user.getUsername(), role);
        
        // 6. 返回登录响应
        return new UserLoginResponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getAvatar(),
                role
        );
    }
    
    @Override
    public User getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        // 不返回密码
        user.setPassword(null);
        return user;
    }
    
    @Override
    public User getUserByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        // 不返回密码
        user.setPassword(null);
        return user;
    }
    
    @Override
    public UserInfoResponse getUserInfo(Long userId) {
        log.info("获取用户信息，用户ID: {}", userId);
        
        // 1. 查询用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            log.warn("用户不存在，用户ID: {}", userId);
            throw new BusinessException("用户不存在");
        }
        
        // 2. 转换为响应DTO
        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(user, response);
        
        // 3. 手机号脱敏处理
        response.maskPhone();
        
        log.info("获取用户信息成功，用户ID: {}", userId);
        return response;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoResponse updateUserInfo(Long userId, UserUpdateRequest request) {
        log.info("更新用户信息开始，用户ID: {}", userId);
        
        // 1. 查询用户是否存在
        User user = userMapper.selectById(userId);
        if (user == null) {
            log.warn("用户不存在，用户ID: {}", userId);
            throw new BusinessException("用户不存在");
        }
        
        // 2. 更新用户信息（只更新非空字段）
        boolean needUpdate = false;
        
        if (StringUtils.hasText(request.getNickname())) {
            user.setNickname(request.getNickname());
            needUpdate = true;
        }
        
        if (StringUtils.hasText(request.getAvatar())) {
            user.setAvatar(request.getAvatar());
            needUpdate = true;
        }
        
        if (request.getGender() != null) {
            user.setGender(request.getGender());
            needUpdate = true;
        }
        
        if (request.getSignature() != null) {
            // 允许设置为空字符串来清除签名
            user.setSignature(request.getSignature());
            needUpdate = true;
        }
        
        // 3. 如果有更新，则保存到数据库
        if (needUpdate) {
            int result = userMapper.updateById(user);
            if (result <= 0) {
                log.error("更新用户信息失败，用户ID: {}", userId);
                throw new BusinessException("更新用户信息失败");
            }
            log.info("更新用户信息成功，用户ID: {}", userId);
        } else {
            log.info("没有需要更新的字段，用户ID: {}", userId);
        }
        
        // 4. 返回更新后的用户信息
        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(user, response);
        response.maskPhone();
        
        return response;
    }

    @Override
    public IPage<UserInfoResponse> searchUsers(String keyword, Long currentUserId, int page, int size) {
        log.info("搜索用户，关键词: {}, 当前用户ID: {}", keyword, currentUserId);

        if (page < 1) page = 1;
        if (size < 1 || size > 50) size = 10;

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(User::getUsername, kw).or().like(User::getNickname, kw));
        }

        // 排除当前用户自身
        if (currentUserId != null) {
            wrapper.ne(User::getId, currentUserId);
        }

        // 只返回正常状态的用户
        wrapper.eq(User::getStatus, 1);
        wrapper.orderByAsc(User::getId);

        Page<User> pageParam = new Page<>(page, size);
        IPage<User> userPage = userMapper.selectPage(pageParam, wrapper);

        // 转换为响应 DTO（脱敏手机号，不暴露密码）
        Page<UserInfoResponse> responsePage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        responsePage.setRecords(
                userPage.getRecords().stream().map(u -> {
                    UserInfoResponse r = new UserInfoResponse();
                    BeanUtils.copyProperties(u, r);
                    r.maskPhone();
                    return r;
                }).collect(java.util.stream.Collectors.toList())
        );

        log.info("搜索用户完成，关键词: {}, 共{}条", keyword, userPage.getTotal());
        return responsePage;
    }

    @Override
    public void sendResetCode(SendCodeRequest request) {
        log.info("发送密码重置验证码，用户名: {}", request.getUsername());

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            log.warn("发送验证码失败：用户名不存在 - {}", request.getUsername());
            throw new BusinessException("用户名不存在");
        }

        if (!StringUtils.hasText(user.getEmail())) {
            log.warn("发送验证码失败：用户未绑定邮箱 - {}", request.getUsername());
            throw new BusinessException("该账号未绑定邮箱，无法通过邮箱找回密码");
        }

        String code = String.format("%06d", new SecureRandom().nextInt(1000000));
        String redisKey = RESET_CODE_PREFIX + user.getEmail();
        redisTemplate.opsForValue().set(redisKey, code, CODE_TTL_MINUTES, TimeUnit.MINUTES);

        emailService.sendVerificationCode(user.getEmail(), code);
        log.info("密码重置验证码已发送，用户名: {}, 邮箱: {}", request.getUsername(), user.getEmail());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPasswordByCode(ForgetPasswordRequest request) {
        log.info("重置密码，邮箱: {}", request.getEmail());

        String redisKey = RESET_CODE_PREFIX + request.getEmail();
        String savedCode = redisTemplate.opsForValue().get(redisKey);

        if (!StringUtils.hasText(savedCode)) {
            log.warn("重置密码失败：验证码已过期，邮箱: {}", request.getEmail());
            throw new BusinessException("验证码已过期，请重新获取");
        }

        if (!savedCode.equals(request.getCode())) {
            log.warn("重置密码失败：验证码错误，邮箱: {}", request.getEmail());
            throw new BusinessException("验证码错误");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, request.getEmail());
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            log.warn("重置密码失败：邮箱未注册 - {}", request.getEmail());
            throw new BusinessException("该邮箱未注册");
        }

        user.setPassword(PasswordUtil.encode(request.getNewPassword()));
        int result = userMapper.updateById(user);
        if (result <= 0) {
            log.error("重置密码失败：数据库更新失败，邮箱: {}", request.getEmail());
            throw new BusinessException("密码重置失败，请稍后重试");
        }

        redisTemplate.delete(redisKey);
        log.info("密码重置成功，邮箱: {}", request.getEmail());
    }
}

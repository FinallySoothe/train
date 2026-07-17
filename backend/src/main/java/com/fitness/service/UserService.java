package com.fitness.service;

import com.fitness.common.BizException;
import com.fitness.config.JwtUtil;
import com.fitness.entity.User;
import com.fitness.repository.*;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepo;
    private final JwtUtil jwtUtil;
    private final TransactionTemplate txTemplate;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @PersistenceContext
    private EntityManager em;

    /** 启动时：如无用户则创建默认账号，并把现有数据归到该用户下 */
    // @PostConstruct 不走代理，@Transactional 无效，需用 TransactionTemplate 手动开事务
    @PostConstruct
    public void initDefaultUser() {
        txTemplate.executeWithoutResult(status -> {
            if (userRepo.count() == 0) {
                User user = new User();
                user.setUsername("default");
                user.setPassword(encoder.encode("123456"));
                userRepo.save(user);

                Long uid = user.getId();
                em.createNativeQuery("UPDATE workout_session SET user_id = ?1 WHERE user_id IS NULL")
                        .setParameter(1, uid).executeUpdate();
                em.createNativeQuery("UPDATE workout_set_log SET user_id = ?1 WHERE user_id IS NULL")
                        .setParameter(1, uid).executeUpdate();
                em.createNativeQuery("UPDATE meal_log SET user_id = ?1 WHERE user_id IS NULL")
                        .setParameter(1, uid).executeUpdate();
                em.createNativeQuery("UPDATE weight_record SET user_id = ?1 WHERE user_id IS NULL")
                        .setParameter(1, uid).executeUpdate();
            }
        });
    }

    @Transactional
    public void register(String username, String password) {
        if (username == null || username.length() < 3 || username.length() > 20) {
            throw new BizException("用户名需 3~20 位");
        }
        if (!username.matches("^[a-zA-Z0-9_]+$")) {
            throw new BizException("用户名只能包含字母、数字、下划线");
        }
        if (password == null || password.length() < 4) {
            throw new BizException("密码至少 4 位");
        }
        if (userRepo.existsByUsername(username)) {
            throw new BizException("用户名已被注册");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(encoder.encode(password));
        userRepo.save(user);
    }

    public String login(String username, String password) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new BizException("用户名或密码错误"));
        if (!encoder.matches(password, user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        return jwtUtil.generateToken(user.getId());
    }
}

package edu.sufe.dao;

import edu.sufe.controller.UserController;
import edu.sufe.util.PasswordEncoderUtil;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import edu.sufe.bean.UserBean;

//因此转用javascript中的moment库
import java.util.List;

@Slf4j
@Service("userDaoImpl") //@Service为给类增加别名
public class UserDaoImpl implements UserDao {
    // 创建Logger对象，通常使用LoggerFactory.getLogger(当前类名.class)来创建
    private static final Logger logger = LoggerFactory.getLogger(UserDaoImpl.class);
    @Autowired //是用在JavaBean中的注解，通过byType形式，用来给指定的字段或方法注入所需的外部资源。
    private JdbcTemplate jdbcTemplate; //jdbc连接工具类

    //查询所有数据
    @Override
    public List<UserBean> findAll() {
        String sql = "select * from user";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<UserBean>(UserBean.class));
    }


    //查询指定name
    @Override
    public List<UserBean> findByUserName(String username) {
        String sql = "select * from user where username=?";
        Object[] params = new Object[]{username};
        return jdbcTemplate.query(
                sql,
                params,
                new BeanPropertyRowMapper<UserBean>(UserBean.class));
    }

    //增-修改为加密存储密码
    @Override
    public boolean addUser(UserBean user) {
        String username = user.getUsername();
        List<UserBean> users = this.findByUserName(username);
        if (users.size() > 0) {
            logger.info(username + "已存在");
            return false;
        }
        String sql = "insert into user(username,password,email,tel,createTime,updateTime)values(?,?,?,?,NOW(),NOW())";
        Object[] params = {user.getUsername(), PasswordEncoderUtil.encode(user.getPassword()), user.getEmail(), user.getTel()};
        return jdbcTemplate.update(sql, params) > 0;
    }

    //    改-修改为加密存储密码
    @Override
    public boolean updateByUserName(String password, String username) {
        String sql = "update user set password=? where username=?";
        Object[] params = {username, PasswordEncoderUtil.encode(password)};
        return jdbcTemplate.update(sql, params) > 0;
    }

    //改-修改为加密存储密码
    @Override
    public boolean updateUserInfo(String currentUserName, String email, String tel, String password) {
        String sql = "UPDATE user SET email=?, tel=?, password=?, updateTime=NOW() WHERE username=?";
        Object[] params = {
                email, tel, PasswordEncoderUtil.encode(password),
                currentUserName
        };
        return jdbcTemplate.update(sql, params) > 0;
    }

    public boolean levelUp(String username) {
        String sql = "UPDATE user SET exp = exp + 1 WHERE username = ?";
        Object[] params = new Object[]{username};
        // 执行更新操作，如果影响的行数大于0，则返回true
        return jdbcTemplate.update(sql, params) > 0;
    }

    // 验证用户密码
    public boolean validatePassword(String username, String rawPassword) {
        List<UserBean> users = this.findByUserName(username);
        if (users.isEmpty()) {
            return false;
        }

        UserBean user = users.get(0);
        String storedPassword = user.getPassword();

        return PasswordEncoderUtil.matches(rawPassword, storedPassword);
    }


    //删
    @Override
    public boolean deleteByUserName(String username) {
        String sql = "delete from user where username=?";
        Object[] params = {username};
        return jdbcTemplate.update(sql, params) > 0;
    }


    /**
     * 迁移现有用户的明文密码为哈希密码
     * 这个方法应该在系统初始化时调用一次
     */
    public void migratePlainPasswordsToHash() {
        List<UserBean> allUsers = this.findAll();
        int migratedCount = 0;

        for (UserBean user : allUsers) {
            String currentPassword = user.getPassword();

            // 检查密码是否已经是哈希格式，如果不是则迁移
            if (currentPassword != null && !PasswordEncoderUtil.isEncoded(currentPassword)) {
                String encodedPassword = PasswordEncoderUtil.encode(currentPassword);

                String sql = "UPDATE user SET password = ?, updateTime = NOW() WHERE username = ?";
                jdbcTemplate.update(sql, encodedPassword, user.getUsername());
                migratedCount++;

                logger.info("已迁移用户 {} 的密码", user.getUsername());
            }
        }

        logger.info("密码迁移完成，共迁移 {} 个用户", migratedCount);
    }
}

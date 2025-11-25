package edu.sufe.component;

import edu.sufe.dao.UserDaoImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class PasswordMigrationRunner implements CommandLineRunner {

    @Autowired
    private UserDaoImpl userDaoImpl;

    @Override
    public void run(String... args) throws Exception {
        // 系统启动时自动执行密码迁移
        userDaoImpl.migratePlainPasswordsToHash();
    }
}
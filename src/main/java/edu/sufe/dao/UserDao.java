package edu.sufe.dao;
import edu.sufe.bean.UserBean;
import java.util.List;
public interface UserDao {
    List<UserBean> findAll();
    List<UserBean> findByUserName(String username);
    boolean addUser(UserBean user);
    boolean updateByUserName(String username,String password);
    boolean deleteByUserName(String username);

    boolean updateUserInfo(String currentusername,String em,String te,String pwd);
    boolean levelUp(String username);
    // 可选：添加密码验证方法到接口
     boolean validatePassword(String username, String rawPassword);
}
